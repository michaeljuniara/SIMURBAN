package simurban.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import simurban.services.LaporanPenangananBencanaService;

@Controller
public class PetugasController {

    private final LaporanPenangananBencanaService laporanPenangananService;

    public PetugasController(LaporanPenangananBencanaService laporanPenangananService) {
        this.laporanPenangananService = laporanPenangananService;
    }

    @GetMapping("/petugas/beranda")
    public String berandaPetugas(Model model) {
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanHilangPerProvinsi());
        return "petugas/beranda";
    }

    @GetMapping("/petugas/detail-laporan")
    public String detailLaporan() {
        return "petugas/DetailLaporan";
    }

    @GetMapping("/petugas/detail-laporan-terverivikasi")
    public String detailLaporanTerverifikasi() {
        return "petugas/DetailLaporanTerverifikasi";
    }

    @GetMapping("/petugas/detail-pengumuman")
    public String detailPengumuman() {
        return "petugas/DetailPengumuman";
    }

    @GetMapping("/petugas/edit-detail-pengumuman")
    public String editDetailPengumuman() {
        return "petugas/EditDetailPengumuman";
    }
}