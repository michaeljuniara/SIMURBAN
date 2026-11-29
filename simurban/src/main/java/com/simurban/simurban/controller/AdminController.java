package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin")
    public String admin() {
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

    @GetMapping("admin/list-akun-petugas")
    public String listAkunPetugas() {
        return "admin/ListPetugas";
    }

    @GetMapping("/admin/list-akun-warga")
    public String listAkunWarga() {
        return "admin/ListWarga";
    }

    @GetMapping("/admin/list-akun-warga/detail-akun-warga")
    public String detailAkunWarga() {
        return "admin/ListWarga";
    }

}