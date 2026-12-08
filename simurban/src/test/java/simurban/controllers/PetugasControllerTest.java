package simurban.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import simurban.services.LaporanPenangananBencanaService;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ExtendWith(MockitoExtension.class)
class PetugasControllerTest {

    @Mock
    private LaporanPenangananBencanaService handlingService; 

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PetugasController controller = new PetugasController(handlingService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getBeranda_mengembalikanDashboardDanDataKorbanHilang() throws Exception {
        when(handlingService.ambilTotalKorbanPerProvinsi()).thenReturn(Map.of("32", 3L));
        mockMvc.perform(get("/petugas/beranda"))
                .andExpect(status().isOk())
                .andExpect(view().name("petugas/beranda"))
                .andExpect(model().attribute("korbanHilangMap", Map.of("32", 3L)));
        verify(handlingService).ambilTotalKorbanPerProvinsi();
    }

    @Test
    void getDetailLaporan_mengembalikanViewDetailLaporan() throws Exception {
        mockMvc.perform(get("/petugas/detail-laporan"))
                .andExpect(status().isOk())
                .andExpect(view().name("petugas/DetailLaporan"));
    }

    @Test
    void getDetailLaporanTerverifikasi_mengembalikanViewTerverifikasi() throws Exception {
        mockMvc.perform(get("/petugas/detail-laporan-terverivikasi"))
                .andExpect(status().isOk())
                .andExpect(view().name("petugas/DetailLaporanTerverifikasi"));
    }

    @Test
    void getDetailPengumuman_mengembalikanViewDetailPengumuman() throws Exception {
        mockMvc.perform(get("/petugas/detail-pengumuman"))
                .andExpect(status().isOk())
                .andExpect(view().name("petugas/DetailPengumuman"));
    }

    @Test
    void getEditDetailPengumuman_mengembalikanViewEditDetailPengumuman() throws Exception {
        mockMvc.perform(get("/petugas/edit-detail-pengumuman"))
                .andExpect(status().isOk())
                .andExpect(view().name("petugas/EditDetailPengumuman"));
    }
}
