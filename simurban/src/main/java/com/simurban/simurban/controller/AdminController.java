package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/ListWarga")
    public String pengumuman() {
        return "admin/ListWarga";
    }

    @GetMapping("/ListPetugas")
    public String laporanTerverifikasi() {
        return "admin/ListPetugas";
    }

    @GetMapping("/admin/listakunpetugas")
    public String listAkunPetugas() {
        return "admin/ListPetugas";
    }

    @GetMapping("/admin/listakunwarga")
    public String listAkunWarga() {
        return "admin/ListWarga";
    }

    @GetMapping("/admin/listakunwarga/detailakunwarga")
    public String detailAkunWarga() {
        return "admin/ListWarga";
    }
}