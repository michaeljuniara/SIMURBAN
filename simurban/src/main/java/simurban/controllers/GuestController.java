package simurban.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import simurban.services.LaporanPenangananBencanaService;

@Controller
public class GuestController {
    private final LaporanPenangananBencanaService laporanPenangananService;

    public GuestController(LaporanPenangananBencanaService laporanPenangananService) {
        this.laporanPenangananService = laporanPenangananService;
    }

    @GetMapping({ "/", "/guest/beranda" })
    public String beranda(Model model) {
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanPerProvinsi());
        return "guest/Beranda";
    }
}