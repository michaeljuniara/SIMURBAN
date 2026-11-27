package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PetugasController {

    @GetMapping("/laporan-bencana")
    public String laporanBencana() {
        return "petugas/LaporanBencana";
    }

    @GetMapping("/pengumuman")
    public String pengumuman() {
        return "petugas/Pengumuman";
    }

    @GetMapping("/laporan-terverifikasi")
    public String laporanTerverifikasi() {
        return "petugas/LaporanTerverifikasi";
    }

    @GetMapping("/laporan-penanganan")
    public String laporanPenanganan() {
        return "petugas/LaporanPenanganan";
    }

    @GetMapping("/FormLaporanPenanganan")
    public String tampilkanFormPenanganan() {
        return "petugas/FormLaporanPenanganan";
    }

}