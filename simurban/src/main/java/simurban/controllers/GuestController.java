package simurban.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import simurban.services.LaporanPenangananBencanaService;

@Controller
public class GuestController {
    @GetMapping("/guest/beranda")
    public String beranda() {
        return "guest/Beranda";
    }

    @GetMapping("/guest/login")
    public String login() {
        return "guest/Login";
    }
}
