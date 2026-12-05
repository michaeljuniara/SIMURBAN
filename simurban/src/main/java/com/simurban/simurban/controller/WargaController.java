package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class WargaController {

    @GetMapping("/warga")
    public String warga(HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/Beranda";
    }

    //melakukan pelaporan bencana
    @GetMapping("/warga/lapor-bencana")
    public String formLapor(HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/LaporBencana";
    }

    @PostMapping("/warga/lapor-bencana")
    public String kirimLapor(@RequestParam String judul, @RequestParam String tipe, @RequestParam String deskripsi, @RequestParam String tingkat_keparahan, @RequestParam String id_desa, HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "redirect:/warga/riwayat-laporan";
    }

    //menampilkan riwayat laporan milik warga yang login
    @GetMapping("/warga/riwayat-laporan")
    public String riwayat(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/RiwayatLaporan";
    }

    //menampilkan semua laporan yang sudah diverifikasi 
    @GetMapping("/warga/laporan-terverifikasi")
    public String terverifikasi(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/LaporanTerverifikasi";
    }
}