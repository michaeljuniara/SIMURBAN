package simurban.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import simurban.services.AdminService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private AdminService adminService;

    private boolean bukanAdmin(HttpSession s) {
        return !"ADMIN".equals(s.getAttribute("loggedInRole"));
    }

    @GetMapping("/beranda")
    public String beranda(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        model.addAttribute("roleAktif", "ADMIN");
        model.addAttribute("isLoggedIn", true);
        return "Beranda";
    }

    @GetMapping("/warga")
    public String listWarga(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        model.addAttribute("daftarWarga", adminService.listWarga());
        return "admin/ListAkunWarga";
    }

    @PostMapping("/warga/{nik}/toggle-status")
    public String toggleWarga(@PathVariable String nik, HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        adminService.toggleWarga(nik, (String) s.getAttribute("loggedInEmail"));
        return "redirect:/admin/warga";
    }

    @GetMapping("/petugas")
    public String listPetugas(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        model.addAttribute("daftarPetugas", adminService.listPetugas());
        return "admin/ListAkunPetugas";
    }

    @PostMapping("/petugas/{id}/toggle-status")
    public String togglePetugas(@PathVariable Integer id, HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        adminService.togglePetugas(id, (String) s.getAttribute("loggedInEmail"));
        return "redirect:/admin/petugas";
    }
}