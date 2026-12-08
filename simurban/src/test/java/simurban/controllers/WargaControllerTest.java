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
class WargaControllerTest {

    @Mock
    private LaporanPenangananBencanaService handlingService; 

    private MockMvc mockMvc; 

    @BeforeEach
    void setUp() {
        WargaController controller = new WargaController(handlingService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getBeranda_mengembalikanDashboardDanDataKorbanHilang() throws Exception {
        when(handlingService.ambilTotalKorbanPerProvinsi()).thenReturn(Map.of("32", 4L));
        mockMvc.perform(get("/warga/beranda"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/beranda"))
                .andExpect(model().attribute("korbanHilangMap", Map.of("32", 4L)));
    }

    @Test
    void getProfil_mengembalikanViewDanDataKorbanHilang() throws Exception {
        when(handlingService.ambilTotalKorbanPerProvinsi()).thenReturn(Map.of("33", 1L));
        mockMvc.perform(get("/warga/profil"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/profil"))
                .andExpect(model().attribute("korbanHilangMap", Map.of("33", 1L)));
    }

    @Test
    void getEditProfil_mengembalikanViewEditProfil() throws Exception {
        mockMvc.perform(get("/warga/edit-profil"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/EditProfil"));
    }

    @Test
    void getRiwayatLaporan_mengembalikanViewRiwayatLaporan() throws Exception {
        mockMvc.perform(get("/warga/riwayat-laporan"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/RiwayatLaporan"));
    }

    @Test
    void getLaporanTerverifikasi_mengembalikanViewWarga() throws Exception {
        mockMvc.perform(get("/warga/laporan-terverifikasi"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/LaporanTerverifikasi"));
    }

    @Test
    void getEditDetailLaporan_mengembalikanViewEditDetailLaporan() throws Exception {
        mockMvc.perform(get("/warga/edit-detail-laporan"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/EditDetailLaporan"));
    }

    @Test
    void getLaporBencana_mengembalikanViewFormLaporan() throws Exception {
        mockMvc.perform(get("/warga/lapor-bencana"))
                .andExpect(status().isOk())
                .andExpect(view().name("warga/LaporBencana"));
    }
}
