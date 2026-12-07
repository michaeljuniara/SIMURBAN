package com.simurban.simurban.services;

import com.simurban.simurban.repositories.laporan.*;
import com.simurban.simurban.repositories.orang.PetugasRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LaporanPenangananBencanaServiceTest {
    @Mock LaporanBencanaRepository laporan; @Mock LaporanPenangananBencanaRepository penanganan;
    @Mock PetugasRepository petugas; @Mock FileStorageService storage;
    @InjectMocks LaporanPenangananBencanaService service;

    @Test void ambilTotalKorbanHilangPerProvinsi_mengubahBarisMenjadiMap() {
        when(penanganan.sumKorbanHilangTerverifikasiPerProvinsi()).thenReturn(Collections.singletonList(new Object[]{"32", 7L}));
        assertEquals(7L,service.ambilTotalKorbanHilangPerProvinsi().get("32"));
    }
    @Test void ambilTotalKorbanHilangPerProvinsi_tidakAdaDataMapKosong() {
        when(penanganan.sumKorbanHilangTerverifikasiPerProvinsi()).thenReturn(List.of());
        assertTrue(service.ambilTotalKorbanHilangPerProvinsi().isEmpty());
    }
}
