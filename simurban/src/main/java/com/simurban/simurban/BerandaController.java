package com.simurban.simurban;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class BerandaController {

    @GetMapping("/")
    public String Beranda() {
        return "petugas/Beranda";
    }
}