package simurban.controller;

import simurban.controllers.WargaController;
import simurban.services.LaporanPenangananBencanaService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WargaControllerTest {
    @Test void berandaWarga_mengisiDataDanView() {
        LaporanPenangananBencanaService s=mock(LaporanPenangananBencanaService.class);
        when(s.ambilTotalKorbanHilangPerProvinsi()).thenReturn(Map.of("32",4L));
        ExtendedModelMap m=new ExtendedModelMap();
        assertEquals("warga/beranda",new WargaController(s).berandaWarga(m));
        assertEquals(Map.of("32",4L),m.getAttribute("korbanHilangMap"));
    }
    @Test void riwayatLaporan_mengembalikanView() { assertEquals("warga/RiwayatLaporan",new WargaController(mock(LaporanPenangananBencanaService.class)).riwayatLaporan()); }
    @Test void laporanTerverifikasi_mengembalikanViewPetugas() { assertEquals("petugas/LaporanTerverifikasi",new WargaController(mock(LaporanPenangananBencanaService.class)).laporanTerverifikasi()); }
}
