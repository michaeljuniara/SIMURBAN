package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin")
    public String admin() {
        return "admin/Beranda";
    }

    @GetMapping("/admin/list-warga")
    public String listWarga() {
        return "admin/ListWarga";
    }

    @GetMapping("/admin/list-petugas")
    public String listPetugas() {
        return "admin/ListPetugas";
    }

    @GetMapping("/admin/daftar-akun-petugas")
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
