package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.orang.*;
import com.simurban.simurban.repositories.orang.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {
    @Mock AdminRepository admins; @Mock PetugasRepository petugas; @Mock WargaRepository warga;
    @InjectMocks AdminService service;

    @Test void ubahStatusWarga_adminValidMengubahStatusDanPencatat() {
        Admin a=Admin.builder().nama("Admin").email("admin@mail.com").password("pw").build();
        Warga w=Warga.builder().nik("3273010101010001").nama("Budi").email("b@mail.com").password("pw").build();
        when(admins.findByEmail("admin@mail.com")).thenReturn(Optional.of(a));
        when(warga.findById(w.getNik())).thenReturn(Optional.of(w));
        when(warga.save(w)).thenReturn(w);
        Warga result=service.ubahStatusWarga(w.getNik(),StatusKeaktifan.non_aktif,"admin@mail.com");
        assertEquals(StatusKeaktifan.non_aktif,result.getStatus_keaktifan());
        assertSame(a,result.getUpdated_by_admin());
    }
    @Test void ubahStatusWarga_adminTidakDitemukanGagal() {
        when(admins.findByEmail("x@mail.com")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,()->service.ubahStatusWarga("3273010101010001",StatusKeaktifan.aktif,"x@mail.com"));
        verify(warga,never()).save(any());
    }
    @Test void ubahStatusPetugas_petugasTidakDitemukanGagal() {
        Admin a=Admin.builder().nama("Admin").email("admin@mail.com").password("pw").build();
        when(admins.findByEmail("admin@mail.com")).thenReturn(Optional.of(a));
        when(petugas.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,()->service.ubahStatusPetugas(99,StatusKeaktifan.aktif,"admin@mail.com"));
    }
}
