package simurban.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;


class GuestControllerTest {

    private MockMvc mockMvc; 

    @BeforeEach
    void setUp() {
        GuestController controller = new GuestController();
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getBeranda_mengembalikanHalamanGuest() throws Exception {
        mockMvc.perform(get("/guest/beranda"))
                .andExpect(status().isOk())
                .andExpect(view().name("guest/Beranda"));
    }

    @Test
    void getLogin_mengembalikanHalamanLogin() throws Exception {
        mockMvc.perform(get("/guest/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("guest/Login"));
    }

    @Test
    void postLaporBencana_guestTidakMemilikiEndpointSubmit() throws Exception {
        mockMvc.perform(post("/guest/lapor-bencana"))
                .andExpect(status().isNotFound());
    }
}
