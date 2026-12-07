package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.simurban.simurban.services.LaporanPenangananBencanaService;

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

    @GetMapping("/list-warga")
    public String listWarga() {
        return "admin/ListWarga";
    }

    @GetMapping("/list-petugas")
    public String listPetugas() {
        return "admin/ListPetugas";
    }

    @GetMapping("admin/daftar-akun-petugas")
    public String daftarAkunPetugas() {
        return "admin/DaftarPetugas";
    }

    @GetMapping("/admin/daftar-akun-warga")
    public String daftarAkunWarga() {
        return "admin/DaftarWarga";
    }

    @GetMapping("/admin/daftar-akun-warga/detail-akun-warga")
    public String detailAkunWarga() {
        return "admin/DetailWarga";
    }

    @GetMapping("/admin/daftar-akun-warga/detail-akun-petugas")
    public String detailAkunPetugas() {
        return "admin/detailPetugas";
    }

}