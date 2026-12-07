package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.simurban.simurban.services.LaporanPenangananBencanaService;
    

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

    @GetMapping("/petugas/laporan-bencana")
    public String laporanBencana() {
        return "petugas/LaporanBencana";
    }

    @GetMapping("/petugas/pengumuman")
    public String pengumuman() {
        return "petugas/Pengumuman";
    }

    @GetMapping("/petugas/laporan-terverifikasi")
    public String laporanTerverifikasi() {
        return "petugas/LaporanTerverifikasi";
    }

    @GetMapping("/petugas/laporan-penanganan")
    public String laporanPenanganan() {
        return "petugas/LaporanPenanganan";
    }

    @GetMapping("/petugas/form-laporan-penanganan")
    public String tampilkanFormPenanganan() {
        return "petugas/FormLaporanPenanganan";
    }

    @GetMapping("/petugas/verifikasi-laporan")
    public String verfikasiLaporan() {
        return "petugas/VerifikasiLaporan";
    }

    @GetMapping("/petugas/tolak-laporan")
    public String tolakLaporan() {
        return "petugas/TolakLaporan";
    }

}