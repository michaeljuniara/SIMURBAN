package simurban.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import simurban.services.LaporanPenangananBencanaService;

@Controller
public class AdminController {

    private final LaporanPenangananBencanaService laporanPenangananService;

    public AdminController(LaporanPenangananBencanaService laporanPenangananService) {
        this.laporanPenangananService = laporanPenangananService;
    }

    @GetMapping({ "/admin", "/admin/beranda" })
    public String berandaAdmin(Model model) {
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanHilangPerProvinsi());
        return "admin/Beranda";
    }

    @GetMapping("/admin/aktifkan-akun")
    public String aktifkanAkun() {
        return "admin/AktifkanAkun";
    }

    @GetMapping("/admin/edit-profil")
    public String editProfil() {
        return "admin/EditProfil";
    }

    @GetMapping("/admin/non-aktifkan-akun")
    public String nonAktifkanAkun() {
        return "admin/NonAktifkanAkun";
    }

    @GetMapping("/admin/profil")
    public String profil() {
        return "admin/Profil";
    }
}