package com.simurban.simurban.controller;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
    private final JdbcTemplate db;

    public AuthController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/Login";
    }

    //satu form login untuk 3 role
    @PostMapping("/login")
    public String prosesLogin(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
        //cek tabel admin
        Map<String, Object> user = cari("admin", email, password);
        if (user != null) {
            simpan(session, "admin", user.get("id_admin").toString(), user);
            return "redirect:/admin";
        }
        //cek tabel petugas
        user = cari("petugas", email, password);
        if (user != null) {
            if (nonaktif(user)){
                return gagal(model, "Akun petugas dinonaktifkan.");
            }
            simpan(session, "petugas", user.get("id_petugas").toString(), user);
            return "redirect:/petugas";
        }
        //cek tabel warga
        user = cari("warga", email, password);
        if (user != null) {
            if (nonaktif(user)){
                return gagal(model, "Akun warga dinonaktifkan.");
            }
            simpan(session, "warga", user.get("nik").toString().trim(), user);
            return "redirect:/warga";
        }

        return gagal(model, "Email atau password salah.");
    }

    @GetMapping("/register")
    public String register() {
        return "auth/Register";
    }

    //daftar warga baru. Input: nik, nama, email, no_telepon, password
    @PostMapping("/register")
    public String prosesRegister(@RequestParam String nik, @RequestParam String nama, @RequestParam String email, @RequestParam String no_telepon, @RequestParam String password, Model model) {
        try {
            db.update("INSERT INTO warga (nik, nama, email, password, no_telepon) VALUES (?, ?, ?, ?, ?)", nik, nama, email, password, no_telepon);
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Pendaftaran gagal. NIK atau email sudah terdaftar, atau data tidak valid.");
            return "auth/Register";
        }
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    //cari user di tabel tertentu berdasarkan email dan password 
    private Map<String, Object> cari(String tabel, String email, String password) {
        List<Map<String, Object>> hasil = db.queryForList("SELECT * FROM " + tabel + " WHERE email = ?", email);
        if (hasil.isEmpty()) return null;
        Map<String, Object> user = hasil.get(0); 
        //cek password
        String tersimpan = (String) user.get("password"); 
        if (tersimpan.equals(password)) {
            return user;
        } else {
            return null;
        }
    }

    //cek apakah akun nonaktif
    private boolean nonaktif(Map<String, Object> user) {
        return "non_aktif".equals(String.valueOf(user.get("status_keaktifan")));
    }

    //save role, id dan nama user ke session
    private void simpan(HttpSession session, String role, String id, Map<String, Object> user) {
        session.setAttribute("role", role);
        session.setAttribute("id", id);
        session.setAttribute("nama", user.get("nama"));
    }

    //show halaman login with error message
    private String gagal(Model model, String pesan) {
        model.addAttribute("error", pesan);
        return "auth/Login";
    }
}
