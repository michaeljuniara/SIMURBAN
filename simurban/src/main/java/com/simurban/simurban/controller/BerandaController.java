package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BerandaController {

    @GetMapping("/admin")
    public String admin() {
        return "admin/Beranda";
    }

    @GetMapping("/petugas")
    public String petugas() {
        return "petugas/Beranda";
    }

    @GetMapping("/warga")
    public String warga() {
        return "warga/Beranda";
    }
}