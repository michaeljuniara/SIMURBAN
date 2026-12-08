// package simurban.controller;

// import simurban.services.LaporanPenangananBencanaService;
// import org.junit.jupiter.api.Test;
// import org.springframework.ui.ExtendedModelMap;
// import java.util.Map;
// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.Mockito.*;

// class AdminControllerTest {
//     @Test void berandaAdmin_mengisiDataKorbanHilangDanView() {
//         LaporanPenangananBencanaService service=mock(LaporanPenangananBencanaService.class);
//         when(service.ambilTotalKorbanHilangPerProvinsi()).thenReturn(Map.of("32",2L));
//         AdminController c=new AdminController(service); ExtendedModelMap model=new ExtendedModelMap();
//         assertEquals("admin/Beranda",c.berandaAdmin(model));
//         assertEquals(Map.of("32",2L),model.getAttribute("korbanHilangMap"));
//     }
//     @Test void listWarga_mengembalikanView() { assertEquals("admin/ListWarga",new AdminController(mock(LaporanPenangananBencanaService.class)).listWarga()); }
//     @Test void listPetugas_mengembalikanView() { assertEquals("admin/ListPetugas",new AdminController(mock(LaporanPenangananBencanaService.class)).listPetugas()); }
// }
