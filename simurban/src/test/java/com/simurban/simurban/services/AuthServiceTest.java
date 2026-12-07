package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.orang.Warga;
import com.simurban.simurban.repositories.orang.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock WargaRepository wargaRepository;
    @Mock PetugasRepository petugasRepository;
    @Mock AdminRepository adminRepository;
    @InjectMocks AuthService service;

    @Test void registerWarga_dataValidDisimpanDanDinormalisasi() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(wargaRepository.existsByEmail("budi@mail.com")).thenReturn(false);
        when(adminRepository.findAll()).thenReturn(List.of());
        when(petugasRepository.findAll()).thenReturn(List.of());
        when(wargaRepository.findAll()).thenReturn(List.of());
        when(wargaRepository.save(any(Warga.class))).thenAnswer(i -> i.getArgument(0));

        Warga result=service.registerWarga(" 3273010101010001 "," Budi "," BUDI@MAIL.COM ","pw"," 081234567890 ");
        assertEquals("3273010101010001",result.getNik());
        assertEquals("Budi",result.getNama());
        assertEquals("budi@mail.com",result.getEmail());
        assertEquals(StatusKeaktifan.aktif,result.getStatus_keaktifan());
        verify(wargaRepository).save(any(Warga.class));
    }
    @Test void registerWarga_nikSudahAdaMelemparException() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(true);
        assertThrows(IllegalArgumentException.class,()->service.registerWarga("3273010101010001","Budi","b@mail.com","pw",null));
        verify(wargaRepository,never()).save(any());
    }
    @Test void registerWarga_emailSudahDipakaiMelemparException() {
        when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
        when(adminRepository.existsByEmail("b@mail.com")).thenReturn(false);
        when(petugasRepository.existsByEmail("b@mail.com")).thenReturn(true);
        assertThrows(IllegalArgumentException.class,()->service.registerWarga("3273010101010001","Budi","b@mail.com","pw",null));
        verify(wargaRepository,never()).save(any());
    }
    @Test void normalisasiTelepon_nullDanKosongMenjadiNull() {
        assertNull(AuthService.normalisasiTelepon(null));
        assertNull(AuthService.normalisasiTelepon("  "));
        assertEquals("08123",AuthService.normalisasiTelepon(" 08123 "));
    }
}
