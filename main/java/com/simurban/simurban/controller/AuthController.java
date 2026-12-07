package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.orang.Admin;
import com.simurban.simurban.models.orang.Petugas;
import com.simurban.simurban.models.orang.Warga;
import com.simurban.simurban.repositories.orang.AdminRepository;
import com.simurban.simurban.repositories.orang.PetugasRepository;
import com.simurban.simurban.repositories.orang.WargaRepository;
import com.simurban.simurban.services.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
    private final AuthService authService;
    private final AdminRepository adminRepo;
    private final PetugasRepository petugasRepo;
    private final WargaRepository wargaRepo;

    public AuthController(AuthService authService, AdminRepository adminRepo, PetugasRepository petugasRepo, WargaRepository wargaRepo) {
        this.authService = authService;
        this.adminRepo = adminRepo;
        this.petugasRepo = petugasRepo;
        this.wargaRepo = wargaRepo;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/Login";
    }

    @PostMapping("/login")
    public String prosesLogin(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
        String cleanEmail = email.trim().toLowerCase();

        //cek admin
        Admin admin = adminRepo.findByEmail(cleanEmail).orElse(null);
        if (admin != null && admin.getPassword().equals(password)) {
            simpan(session, "admin", String.valueOf(admin.getId_admin()), admin.getEmail(), admin.getNama());
            return "redirect:/admin";
        }

        //cek petugas
        Petugas petugas = petugasRepo.findByEmail(cleanEmail).orElse(null);
        if (petugas != null && petugas.getPassword().equals(password)) {
            if (petugas.getStatus_keaktifan() == StatusKeaktifan.non_aktif) {
                return gagal(model, "Akun petugas dinonaktifkan.");
            }
            simpan(session, "petugas", String.valueOf(petugas.getId_petugas()), petugas.getEmail(), petugas.getNama());
            return "redirect:/petugas";
        }

        //cek warga
        Warga warga = wargaRepo.findByEmail(cleanEmail).orElse(null);
        if (warga != null && warga.getPassword().equals(password)) {
            if (warga.getStatus_keaktifan() == StatusKeaktifan.non_aktif) {
                return gagal(model, "Akun warga dinonaktifkan.");
            }
            simpan(session, "warga", warga.getNik().trim(), warga.getEmail(), warga.getNama());
            return "redirect:/warga";
        }

        return gagal(model, "Email atau password salah.");
    }

    @GetMapping("/register")
    public String register() {
        return "auth/Register";
    }

    @PostMapping("/register")
    public String prosesRegister(@RequestParam String nik, @RequestParam String nama,
                                @RequestParam String email, @RequestParam String no_telepon,
                                @RequestParam String password, Model model) {
        try {
            authService.registerWarga(nik, nama, email, password, no_telepon);
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/Register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private void simpan(HttpSession session, String role, String id, String email, String nama) {
        session.setAttribute("role", role);
        session.setAttribute("id", id);
        session.setAttribute("email", email);
        session.setAttribute("nama", nama);
    }

    private String gagal(Model model, String pesan) {
        model.addAttribute("error", pesan);
        return "auth/Login";
    }
}