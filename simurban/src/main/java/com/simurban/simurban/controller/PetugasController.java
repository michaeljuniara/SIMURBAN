package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class PetugasController {

    private boolean bukanPetugas(HttpSession s) {
        return !Sesi.role(s, "petugas");
    }

    @GetMapping("/petugas")
    public String petugas(HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "petugas/Beranda";
    }

    //laporan masuk
    @GetMapping("/petugas/laporan-bencana")
    public String daftarMasuk(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("judulHalaman", "Laporan Bencana Masuk");
        model.addAttribute("urlDetail", "/petugas/laporan-bencana/");
        return "petugas/DaftarLaporan";
    }

    @GetMapping("/petugas/laporan-bencana/{id}")
    public String detailMasuk(@PathVariable int id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("id", id);
        return "petugas/LaporanBencana";
    }

    @GetMapping("/petugas/verifikasi-laporan")
    public String konfirmasiVerifikasi(@RequestParam int id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("id", id);
        return "petugas/VerifikasiLaporan";
    }

    @GetMapping("/petugas/tolak-laporan")
    public String konfirmasiTolak(@RequestParam int id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("id", id);
        return "petugas/TolakLaporan";
    }

    @PostMapping("/petugas/laporan/{id}/verifikasi")
    public String verifikasi(@PathVariable int id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "redirect:/petugas/laporan-terverifikasi";
    }

    @PostMapping("/petugas/laporan/{id}/tolak")
    public String tolak(@PathVariable int id, @RequestParam String catatan_penolakan, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "redirect:/petugas/laporan-bencana";
    }

    //laporan terverifikasi
    @GetMapping("/petugas/laporan-terverifikasi")
    public String daftarTerverifikasi(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("judulHalaman", "Laporan Terverifikasi");
        model.addAttribute("urlDetail", "/petugas/laporan-terverifikasi/");
        return "petugas/DaftarLaporan";
    }

    @GetMapping("/petugas/laporan-terverifikasi/{id}")
    public String detailTerverifikasi(@PathVariable int id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("id", id);
        return "petugas/LaporanTerverifikasi";
    }

    //laporan penanganan
    @GetMapping("/petugas/laporan-penanganan")
    public String daftarPenanganan(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "petugas/LaporanPenanganan";
    }

    @GetMapping("/petugas/form-laporan-penanganan")
    public String formPenanganan(@RequestParam int id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("id", id);
        return "petugas/FormLaporanPenanganan";
    }

    @PostMapping("/petugas/laporan-penanganan")
    public String simpanPenanganan(@RequestParam int id_laporan_bencana, @RequestParam String deskripsi, @RequestParam(defaultValue = "0") int korban_luka, @RequestParam(defaultValue = "0") int korban_meninggal, @RequestParam(defaultValue = "0") int korban_hilang, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "redirect:/petugas/laporan-penanganan";
    }

    @PostMapping("/petugas/laporan/{id}/tutup")
    public String tutup(@PathVariable int id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "redirect:/petugas/laporan-penanganan";
    }

    //pengumuman
    @GetMapping("/petugas/pengumuman")
    public String pengumuman(HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "petugas/Pengumuman";
    }
}