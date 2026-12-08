package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.Admin;
import simurban.models.orang.Warga;
import simurban.repositories.orang.AdminRepository;
import simurban.repositories.orang.PetugasRepository;
import simurban.repositories.orang.WargaRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private WargaRepository wargaRepository; 

    @Mock
    private PetugasRepository petugasRepository; 

    @Mock
    private AdminRepository adminRepository; 

    @InjectMocks
    private AuthService service; 

    @Test
    void registerWarga_dataValidMenyimpanDataTernormalisasiDanPasswordApaAdanya() {
       
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(wargaRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(adminRepository.findAll()).thenReturn(List.of());
        when(petugasRepository.findAll()).thenReturn(List.of());
        when(wargaRepository.findAll()).thenReturn(List.of());
        when(wargaRepository.save(any(Warga.class))).thenAnswer(invocation -> invocation.getArgument(0));

     
        Warga hasil = service.registerWarga(
                " 3273010101010001 ", " Budi Santoso ", " BUDI@MAIL.COM ", "rahasia123", " 081234567890 ");

     
        assertEquals("3273010101010001", hasil.getNik());
        assertEquals("Budi Santoso", hasil.getNama());
        assertEquals("budi@mail.com", hasil.getEmail());
        assertEquals("081234567890", hasil.getNoTelepon());
        assertEquals(StatusKeaktifan.aktif, hasil.getStatusKeaktifan());

      
        assertEquals("rahasia123", hasil.getPassword());
        ArgumentCaptor<Warga> captor = ArgumentCaptor.forClass(Warga.class);
        verify(wargaRepository).save(captor.capture());
        assertEquals("rahasia123", captor.getValue().getPassword());
    }

    @Test
    void registerWarga_nikSudahTerdaftarMenolakPendaftaran() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(true);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.registerWarga("3273010101010001", "Budi", "budi@mail.com", "pw", null));
        assertEquals("NIK sudah terdaftar di sistem", error.getMessage());
        verify(wargaRepository, never()).save(any(Warga.class));
    }

    @Test
    void registerWarga_emailSudahDigunakanAdminMenolakPendaftaran() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("budi@mail.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerWarga("3273010101010001", "Budi", "budi@mail.com", "pw", null));
        verify(wargaRepository, never()).save(any(Warga.class));
    }

    @Test
    void registerWarga_emailSudahDigunakanPetugasMenolakPendaftaran() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("petugas@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("petugas@mail.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerWarga("3273010101010001", "Budi", "petugas@mail.com", "pw", null));
        verify(wargaRepository, never()).save(any(Warga.class));
    }

    @Test
    void registerWarga_emailSudahDigunakanWargaMenolakPendaftaran() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("warga@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("warga@mail.com")).thenReturn(false);
        when(wargaRepository.existsByEmail("warga@mail.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerWarga("3273010101010001", "Budi", "warga@mail.com", "pw", null));
        verify(wargaRepository, never()).save(any(Warga.class));
    }

    @Test
    void registerWarga_nomorTeleponSudahDigunakanMenolakPendaftaran() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(wargaRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(adminRepository.findAll()).thenReturn(List.of(
                Admin.builder().noTelepon("081234567890").build()));

        assertThrows(IllegalArgumentException.class,
                () -> service.registerWarga("3273010101010001", "Budi", "budi@mail.com", "pw", "081234567890"));
        verify(wargaRepository, never()).save(any(Warga.class));
    }

    @Test
    void normalisasiTelepon_nullDanKosongMenghasilkanNull() {
        assertNull(AuthService.normalisasiTelepon(null));
        assertNull(AuthService.normalisasiTelepon("   "));
    }

    @Test
    void normalisasiTelepon_memangkasSpasiDiAwalDanAkhir() {
        assertEquals("081234567890", AuthService.normalisasiTelepon(" 081234567890 "));
    }

    @Test
    void isEmailSudahTerdaftar_mengembalikanTrueJikaEmailAdaPadaSalahSatuRole() {
        when(adminRepository.existsByEmail("same@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("same@mail.com")).thenReturn(true);

        assertTrue(service.isEmailSudahTerdaftar("same@mail.com"));
    }

    @Test
    void isTeleponSudahTerdaftar_mengembalikanFalseJikaSemuaDaftarTidakMemuatNomor() {
        when(adminRepository.findAll()).thenReturn(List.of());
        when(petugasRepository.findAll()).thenReturn(List.of());
        when(wargaRepository.findAll()).thenReturn(List.of());

        assertFalse(service.isTeleponSudahTerdaftar("081234567890"));
    }
}
