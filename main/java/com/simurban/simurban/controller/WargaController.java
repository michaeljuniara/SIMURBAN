package com.simurban.simurban.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.simurban.simurban.models.enums.StatusLaporan;
import com.simurban.simurban.models.enums.TipeBencana;
import com.simurban.simurban.models.enums.TingkatKeparahanBencana;
import com.simurban.simurban.services.LaporanBencanaService;

import jakarta.servlet.http.HttpSession;

@Controller
public class WargaController {
    private final LaporanBencanaService laporanService;

    public WargaController(LaporanBencanaService laporanService) {
        this.laporanService = laporanService;
    }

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
    public String kirimLapor(@RequestParam String judul, @RequestParam TipeBencana tipe, @RequestParam String deskripsi,
                            @RequestParam TingkatKeparahanBencana tingkat_keparahan, @RequestParam String id_desa,
                            @RequestParam(value = "foto", required = false) List<MultipartFile> foto, HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        try {
            laporanService.buatLaporan(Sesi.email(s), id_desa, judul, tipe, tingkat_keparahan, deskripsi, foto);
            return "redirect:/warga/riwayat-laporan";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "warga/LaporBencana";
        }
    }

    //menampilkan riwayat laporan milik warga yang login
    @GetMapping("/warga/riwayat-laporan")
    public String riwayat(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanMilikWarga(Sesi.email(s)));
        return "warga/RiwayatLaporan";
    }

    //menampilkan semua laporan yang sudah diverifikasi
    @GetMapping("/warga/laporan-terverifikasi")
    public String terverifikasi(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanByStatus(StatusLaporan.terverifikasi));
        return "warga/LaporanTerverifikasi";
    }
}