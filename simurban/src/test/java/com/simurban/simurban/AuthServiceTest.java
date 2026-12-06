package com.simurban.simurban;

import com.simurban.simurban.services.AuthService;
import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.orang.Warga;
import com.simurban.simurban.repositories.orang.AdminRepository;
import com.simurban.simurban.repositories.orang.PetugasRepository;
import com.simurban.simurban.repositories.orang.WargaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    private AuthService authService;

    @Test
    void registerWarga_berhasilJikaDataValidDanBelumTerdaftar() {
        // ARRANGE: Simulasikan NIK, email, dan telepon belum ada di database
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("budi@simurban.id")).thenReturn(false);
        when(petugasRepository.existsByEmail("budi@simurban.id")).thenReturn(false);
        when(wargaRepository.existsByEmail("budi@simurban.id")).thenReturn(false);
        when(adminRepository.findAll()).thenReturn(List.of());
        when(petugasRepository.findAll()).thenReturn(List.of());
        when(wargaRepository.findAll()).thenReturn(List.of());

        // Kembalikan objek Warga apa adanya saat method save() dipanggil
        when(wargaRepository.save(any(Warga.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT: Jalankan registerWarga dengan input yang masih berantakan spasinya
        Warga hasil = authService.registerWarga(
                " 3273010101010001 ",
                " Budi Santoso ",
                " BUDI@simurban.id ",
                "rahasia123",
                " 081234567890 ");

        // ASSERT: Pastikan data dirapikan, status aktif, dan save() dipanggil 1x
        assertEquals("3273010101010001", hasil.getNik());
        assertEquals("Budi Santoso", hasil.getNama());
        assertEquals("budi@simurban.id", hasil.getEmail());
        assertEquals("081234567890", hasil.getNo_telepon());
        assertEquals(StatusKeaktifan.aktif, hasil.getStatus_keaktifan());
        verify(wargaRepository, times(1)).save(any(Warga.class));
    }

    @Test
    void registerWarga_gagalJikaNikSudahTerdaftar() {
        // ARRANGE: Simulasikan NIK sudah ada
        when(wargaRepository.existsById("3273010101010001")).thenReturn(true);

        // ACT & ASSERT: Harus melempar IllegalArgumentException dan batal menyimpan
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> authService
                .registerWarga("3273010101010001", "Budi", "budi@simurban.id", "rahasia123", "081234567890"));

        assertEquals("NIK sudah terdaftar di sistem", ex.getMessage());
        verify(wargaRepository, never()).save(any());
    }

    @Test
    void registerWarga_gagalJikaEmailSudahDipakaiPetugas() {
        // ARRANGE: NIK aman, tetapi email sudah dipakai di tabel petugas
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("petugas@simurban.id")).thenReturn(false);
        when(petugasRepository.existsByEmail("petugas@simurban.id")).thenReturn(true);

        // ACT & ASSERT
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.registerWarga("3273010101010001", "Budi", "petugas@simurban.id", "rahasia123", null));

        assertEquals("Email sudah digunakan oleh akun lain", ex.getMessage());
        verify(wargaRepository, never()).save(any());
    }
}