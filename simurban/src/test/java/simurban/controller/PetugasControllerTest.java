// package simurban.controller;

// import simurban.services.LaporanPenangananBencanaService;
// import org.junit.jupiter.api.Test;
// import org.springframework.ui.ExtendedModelMap;
// import java.util.Map;
// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.Mockito.*;

// class PetugasControllerTest {
//     @Test void berandaPetugas_mengisiDataDanView() {
//         LaporanPenangananBencanaService s=mock(LaporanPenangananBencanaService.class);
//         when(s.ambilTotalKorbanHilangPerProvinsi()).thenReturn(Map.of("32",3L));
//         ExtendedModelMap m=new ExtendedModelMap();
//         assertEquals("petugas/beranda",new PetugasController(s).berandaPetugas(m));
//         assertEquals(Map.of("32",3L),m.getAttribute("korbanHilangMap"));
//     }
//     @Test void halamanLaporanBencana_mengembalikanView() { assertEquals("petugas/LaporanBencana",new PetugasController(mock(LaporanPenangananBencanaService.class)).laporanBencana()); }
//     @Test void halamanPengumuman_mengembalikanView() { assertEquals("petugas/Pengumuman",new PetugasController(mock(LaporanPenangananBencanaService.class)).pengumuman()); }
// }
