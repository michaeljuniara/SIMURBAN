package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WargaController {

    @GetMapping("/warga")
    public String warga() {
        return "warga/Beranda";
    }

    @GetMapping("/warga/riwayat-laporan")
    public String riwayatLaporan() {
        return "warga/RiwayatLaporan";
    }

    @GetMapping("/warga/laporan-terverifikasi")
    public String laporanTerverifikasi() {
        return "warga/LaporanTerverifikasi";
    }
    
}
