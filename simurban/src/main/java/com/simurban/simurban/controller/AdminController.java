package com.simurban.simurban.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;
import com.simurban.simurban.repositories.petugasRepository;
import com.simurban.simurban.repositories.wargaRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
    private final wargaRepository wargaRepo;
    private final petugasRepository petugasRepo;

    public AdminController(wargaRepository wargaRepo, petugasRepository petugasRepo) {
        this.wargaRepo = wargaRepo;
        this.petugasRepo = petugasRepo;
    }

    private boolean bukanAdmin(HttpSession s) {
        return !Sesi.role(s, "admin");
    }

    @GetMapping("/admin")
    public String admin(HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        return "admin/Beranda";
    }

    //kelola warga
    @GetMapping("/admin/daftar-akun-warga")
    public String daftarWarga(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        isiDaftarWarga(model, wargaRepo.findAllWarga());
        return "admin/DaftarWarga";
    }

    @GetMapping("/admin/daftar-akun-warga/{nik}")
    public String detailWarga(@PathVariable String nik, HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        Warga warga = wargaRepo.findAllWarga().stream().filter(w -> nik.equals(w.getNik())).findFirst().orElse(null);
        model.addAttribute("akun", warga);
        model.addAttribute("jenis", "warga");
        return "admin/DetailAkun";
    }

    //kelola petugas
    @GetMapping("/admin/daftar-akun-petugas")
    public String daftarPetugas(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        isiDaftarPetugas(model, petugasRepo.findAllPetugas());
        return "admin/DaftarPetugas";
    }

    @GetMapping("/admin/daftar-akun-petugas/{id}")
    public String detailPetugas(@PathVariable String id, HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        Petugas petugas = petugasRepo.findAllPetugas().stream().filter(p -> id.equals(p.getId_petugas())).findFirst().orElse(null);
        model.addAttribute("akun", petugas);
        model.addAttribute("jenis", "petugas");
        return "admin/DetailAkun";
    }

    //isi daftar + angka ringkasan untuk total akun, total akun aktif, total akun nonaktif
    private void isiDaftarWarga(Model model, List<Warga> daftar) {
        long aktif = daftar.stream().filter(w -> "aktif".equalsIgnoreCase(String.valueOf(w.getStatus_keaktifan()))).count();
        model.addAttribute("daftar", daftar);
        model.addAttribute("total", daftar.size());
        model.addAttribute("aktif", aktif);
        model.addAttribute("nonaktif", daftar.size() - aktif);
    }

    private void isiDaftarPetugas(Model model, List<Petugas> daftar) {
        long aktif = daftar.stream().filter(p -> "aktif".equalsIgnoreCase(String.valueOf(p.getStatus_keaktifan()))).count();
        model.addAttribute("daftar", daftar);
        model.addAttribute("total", daftar.size());
        model.addAttribute("aktif", aktif);
        model.addAttribute("nonaktif", daftar.size() - aktif);
    }
}