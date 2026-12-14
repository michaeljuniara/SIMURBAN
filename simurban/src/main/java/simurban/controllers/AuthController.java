package simurban.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import simurban.services.AuthService;

@Controller
public class AuthController {

    @Autowired private AuthService authService;

    @GetMapping({"/", "/beranda"})
    public String beranda(HttpSession session, Model model) {
        String role = (String) session.getAttribute("loggedInRole");
        if ("ADMIN".equals(role)) return "redirect:/admin/beranda";
        if ("PETUGAS".equals(role)) return "redirect:/petugas/beranda";
        model.addAttribute("roleAktif", "WARGA");
        model.addAttribute("isLoggedIn", role != null);
        return "Beranda";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "Login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, RedirectAttributes ra) {
        try {
            AuthService.LoginInfo info = authService.login(email, password);
            session.setAttribute("loggedInRole", info.role());
            session.setAttribute("loggedInEmail", info.email());
            if ("ADMIN".equals(info.role())) return "redirect:/admin/beranda";
            if ("PETUGAS".equals(info.role())) return "redirect:/petugas/beranda";
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "Register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String nik, @RequestParam String nama,
                           @RequestParam String email, @RequestParam String password,
                           @RequestParam(required = false) String noTelepon, RedirectAttributes ra) {
        try {
            authService.registerWarga(nik, nama, email, password, noTelepon);
            ra.addFlashAttribute("successMessage", "Registrasi berhasil. Silakan login.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/profil")
    public String profil(HttpSession session, Model model) {
        String role = (String) session.getAttribute("loggedInRole");
        String email = (String) session.getAttribute("loggedInEmail");
        if (role == null) {
            model.addAttribute("isLoggedIn", false);
            model.addAttribute("backUrl", "/");
            return "Profil";
        }

        AuthService.ProfilInfo p = authService.getProfil(role, email);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("backUrl", p.backUrl());
        model.addAttribute("identifierLabel", p.label());
        model.addAttribute("identifierValue", p.id());
        model.addAttribute("nama", p.nama());
        model.addAttribute("email", p.email());
        model.addAttribute("noTelepon", p.noTelepon());
        return "Profil";
    }

    @PostMapping("/profil/update")
    public String updateProfil(@RequestParam String nama, @RequestParam String email,
                               @RequestParam(required = false) String noTelepon,
                               @RequestParam(required = false) String passwordBaru,
                               HttpSession session, RedirectAttributes ra) {
        String role = (String) session.getAttribute("loggedInRole");
        String oldEmail = (String) session.getAttribute("loggedInEmail");
        if (role == null) return "redirect:/login";

        authService.updateProfil(role, oldEmail, nama, email, noTelepon, passwordBaru);
        session.setAttribute("loggedInEmail", email.trim());
        ra.addFlashAttribute("successMessage", "Profil berhasil diperbarui.");
        return "redirect:/profil";
    }
}