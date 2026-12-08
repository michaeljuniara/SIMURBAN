package simurban.services;

import simurban.repositories.laporan.*;
import simurban.repositories.orang.PetugasRepository;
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
        when(penanganan.sumKorbanTerverifikasiPerProvinsi()).thenReturn(Collections.singletonList(new Object[]{"32", 7L}));
        assertEquals(7L,service.ambilTotalKorbanPerProvinsi().get("32"));
    }
    @Test void ambilTotalKorbanHilangPerProvinsi_tidakAdaDataMapKosong() {
        when(penanganan.sumKorbanTerverifikasiPerProvinsi()).thenReturn(List.of());
        assertTrue(service.ambilTotalKorbanPerProvinsi().isEmpty());
    }
}
