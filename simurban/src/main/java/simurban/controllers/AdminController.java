package simurban.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.Petugas;
import simurban.models.orang.Warga;
import simurban.services.AdminService;
import simurban.services.LaporanPenangananBencanaService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
    private final AdminService adminService;
    private final LaporanPenangananBencanaService laporanPenangananService;

    public AdminController(AdminService adminService, LaporanPenangananBencanaService laporanPenangananService) {
        this.adminService = adminService;
        this.laporanPenangananService = laporanPenangananService;
    }

    private boolean bukanAdmin(HttpSession s) {
        return !Sesi.role(s, "admin");
    }

    @GetMapping({ "/admin", "/admin/beranda" })
    public String berandaAdmin(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanPerProvinsi());
        return "admin/Beranda";
    }

    @GetMapping("/admin/profil")
    public String profil(HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        return "admin/Profil";
    }

    @GetMapping("/admin/edit-profil")
    public String editProfil(HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        return "admin/EditProfil";
    }

    @GetMapping("/admin/aktifkan-akun")
    public String aktifkanAkun(@RequestParam(required = false) String role, @RequestParam(required = false) String id,
                               HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        model.addAttribute("role", role);
        model.addAttribute("id", id);
        return "admin/AktifkanAkun";
    }

    @GetMapping("/admin/non-aktifkan-akun")
    public String nonAktifkanAkun(@RequestParam(required = false) String role, @RequestParam(required = false) String id,
                                  HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        model.addAttribute("role", role);
        model.addAttribute("id", id);
        return "admin/NonAktifkanAkun";
    }

    //kelola warga
    @GetMapping("/admin/daftar-akun-warga")
    public String daftarWarga(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        isiDaftarWarga(model, adminService.ambilSemuaWarga());
        return "admin/DaftarWarga";
    }

    @GetMapping("/admin/daftar-akun-warga/{nik}")
    public String detailWarga(@PathVariable String nik, HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        Warga warga = adminService.ambilSemuaWarga().stream().filter(w -> nik.equals(w.getNik())).findFirst().orElse(null);
        model.addAttribute("akun", warga);
        model.addAttribute("jenis", "warga");
        return "admin/DetailAkun";
    }

    @PostMapping("/admin/daftar-akun-warga/{nik}/status")
    public String ubahStatusWarga(@PathVariable String nik, @RequestParam StatusKeaktifan status, HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        adminService.ubahStatusWarga(nik, status, Sesi.email(s));
        return "redirect:/admin/daftar-akun-warga/" + nik;
    }

    //kelola petugas
    @GetMapping("/admin/daftar-akun-petugas")
    public String daftarPetugas(HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        isiDaftarPetugas(model, adminService.ambilSemuaPetugas());
        return "admin/DaftarPetugas";
    }

    @GetMapping("/admin/daftar-akun-petugas/{id}")
    public String detailPetugas(@PathVariable Integer id, HttpSession s, Model model) {
        if (bukanAdmin(s)) return "redirect:/login";
        Petugas petugas = adminService.ambilSemuaPetugas().stream().filter(p -> id.equals(p.getIdPetugas())).findFirst().orElse(null);
        model.addAttribute("akun", petugas);
        model.addAttribute("jenis", "petugas");
        return "admin/DetailAkun";
    }

    @PostMapping("/admin/daftar-akun-petugas/{id}/status")
    public String ubahStatusPetugas(@PathVariable Integer id, @RequestParam StatusKeaktifan status, HttpSession s) {
        if (bukanAdmin(s)) return "redirect:/login";
        adminService.ubahStatusPetugas(id, status, Sesi.email(s));
        return "redirect:/admin/daftar-akun-petugas/" + id;
    }

    private void isiDaftarWarga(Model model, List<Warga> daftar) {
        long aktif = daftar.stream().filter(w -> w.getStatusKeaktifan() == StatusKeaktifan.aktif).count();
        model.addAttribute("daftar", daftar);
        model.addAttribute("total", daftar.size());
        model.addAttribute("aktif", aktif);
        model.addAttribute("nonaktif", daftar.size() - aktif);
    }

    private void isiDaftarPetugas(Model model, List<Petugas> daftar) {
        long aktif = daftar.stream().filter(p -> p.getStatusKeaktifan() == StatusKeaktifan.aktif).count();
        model.addAttribute("daftar", daftar);
        model.addAttribute("total", daftar.size());
        model.addAttribute("aktif", aktif);
        model.addAttribute("nonaktif", daftar.size() - aktif);
    }
}