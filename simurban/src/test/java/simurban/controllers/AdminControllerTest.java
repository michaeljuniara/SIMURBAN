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
class AdminControllerTest {

    @Mock
    private LaporanPenangananBencanaService handlingService; 

    private MockMvc mockMvc;
    @BeforeEach//inisialisasi 
    void setUp() {
        AdminController controller = new AdminController(handlingService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getAdminRoot_mengembalikanDashboardDanDataKorbanHilang() throws Exception {
        when(handlingService.ambilTotalKorbanPerProvinsi()).thenReturn(Map.of("32", 2L));
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/Beranda"))
                .andExpect(model().attribute("korbanHilangMap", Map.of("32", 2L)));
        verify(handlingService).ambilTotalKorbanPerProvinsi();
    }

    @Test
    void getAktifkanAkun_mengembalikanViewAktifkanAkun() throws Exception {
        mockMvc.perform(get("/admin/aktifkan-akun"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/AktifkanAkun"));
    }

    @Test
    void getEditProfil_mengembalikanViewEditProfil() throws Exception {
        mockMvc.perform(get("/admin/edit-profil"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/EditProfil"));
    }

    @Test
    void getNonAktifkanAkun_mengembalikanViewNonAktifkanAkun() throws Exception {
        mockMvc.perform(get("/admin/non-aktifkan-akun"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/NonAktifkanAkun"));
    }

    @Test
    void getProfil_mengembalikanViewProfil() throws Exception {
        mockMvc.perform(get("/admin/profil"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/Profil"));
    }
}
