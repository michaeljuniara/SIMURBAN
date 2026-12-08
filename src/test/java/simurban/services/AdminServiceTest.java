package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.Admin;
import simurban.models.orang.Petugas;
import simurban.models.orang.Warga;
import simurban.repositories.orang.AdminRepository;
import simurban.repositories.orang.PetugasRepository;
import simurban.repositories.orang.WargaRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PetugasRepository petugasRepository;
    @Mock
    private WargaRepository wargaRepository;

    @InjectMocks
    private AdminService service;

    @Test
    void ubahStatusWarga_adminValidMengubahStatusDanPencatat() {

        Admin admin = Admin.builder().nama("Admin").email("admin@mail.com").build();
        Warga warga = Warga.builder().nik("3273010101010001").nama("Budi").build();
        when(adminRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(admin));
        when(wargaRepository.findById(warga.getNik())).thenReturn(Optional.of(warga));
        when(wargaRepository.save(warga)).thenAnswer(invocation -> invocation.getArgument(0));

        Warga hasil = service.ubahStatusWarga(warga.getNik(), StatusKeaktifan.non_aktif, "admin@mail.com");

        assertEquals(StatusKeaktifan.non_aktif, hasil.getStatusKeaktifan());
        assertSame(admin, hasil.getUpdatedByAdmin());
        verify(wargaRepository).save(warga);
    }

    @Test
    void ubahStatusPetugas_adminValidMengubahStatusDanPencatat() {
        Admin admin = Admin.builder().nama("Admin").email("admin@mail.com").build();
        Petugas petugas = Petugas.builder().idPetugas(7).nama("Petugas").build();
        when(adminRepository.findByEmail("admin@mail.com")).thenReturn(Optional.of(admin));
        when(petugasRepository.findById(7)).thenReturn(Optional.of(petugas));
        when(petugasRepository.save(petugas)).thenAnswer(invocation -> invocation.getArgument(0));

        Petugas hasil = service.ubahStatusPetugas(7, StatusKeaktifan.non_aktif, "admin@mail.com");

        assertEquals(StatusKeaktifan.non_aktif, hasil.getStatusKeaktifan());
        assertSame(admin, hasil.getUpdatedByAdmin());
        verify(petugasRepository).save(petugas);
    }
}
