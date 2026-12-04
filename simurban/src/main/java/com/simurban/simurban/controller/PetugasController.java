package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PetugasController {

    @GetMapping("/petugas")
    public String petugas() {
        return "petugas/Beranda";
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
    public String verifikasiLaporan() {
        return "petugas/VerifikasiLaporan";
    }

    @GetMapping("/petugas/tolak-laporan")
    public String tolakLaporan() {
        return "petugas/TolakLaporan";
    }

}