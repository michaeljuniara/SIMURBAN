package simurban.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import simurban.services.LaporanPenangananBencanaService;

@Controller
public class WargaController {
    private final LaporanPenangananBencanaService laporanPenangananService;

    public WargaController(LaporanPenangananBencanaService laporanPenangananService) {
        this.laporanPenangananService = laporanPenangananService;
    }

    @GetMapping("/warga/beranda")
    public String berandaWarga(Model model) {
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanHilangPerProvinsi());
        return "warga/beranda";
    }

    @GetMapping("/warga/profil")
    public String profilWarga(Model model) {
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanHilangPerProvinsi());
        return "warga/profil";
    }

    @GetMapping("/warga/edit-profil")
    public String editProfilWarga(Model model) {
        return "warga/EditProfil";
    }

    @GetMapping("/warga/riwayat-laporan")
    public String riwayatLaporan() {
        return "warga/RiwayatLaporan";
    }

    @GetMapping("/warga/laporan-terverifikasi")
    public String laporanTerverifikasi() {
        return "warga/LaporanTerverifikasi";
    }

    @GetMapping("/warga/edit-detail-laporan")
    public String editDetailLaporan() {
        return "warga/EditDetailLaporan";
    }

    @GetMapping("/warga/lapor-bencana")
    public String laporBencana() {
        return "warga/LaporBencana";
    }

}
