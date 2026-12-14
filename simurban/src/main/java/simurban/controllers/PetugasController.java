package simurban.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import simurban.models.enums.StatusLaporan;
import simurban.models.laporan.LaporanBencana;
import simurban.models.laporan.LaporanPenangananBencana;
import simurban.services.LaporanService;
import simurban.services.PengumumanService;

import java.io.IOException;
import java.time.LocalDate;

@Controller
@RequestMapping("/petugas")
public class PetugasController {

    @Autowired private LaporanService laporanService;
    @Autowired private PengumumanService pengumumanService;

    private boolean bukanPetugas(HttpSession s) {
        return !"PETUGAS".equals(s.getAttribute("loggedInRole"));
    }

    @GetMapping("/beranda")
    public String beranda(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("roleAktif", "PETUGAS");
        model.addAttribute("isLoggedIn", true);
        return "Beranda";
    }

    @GetMapping("/laporan-bencana")
    public String listMasuk(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftarLaporan", laporanService.listByStatus(StatusLaporan.dikirim));
        model.addAttribute("judulHalaman", "Laporan Bencana Masuk");
        model.addAttribute("baseDetailUrl", "/petugas/laporan-bencana/");
        model.addAttribute("backUrl", "/petugas/beranda");
        return "laporan/ListLaporan";
    }

    @GetMapping("/laporan-bencana/{id}")
    public String detailMasuk(@PathVariable Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("laporanBencana", laporanService.getById(id));
        model.addAttribute("laporanPenanganan", null);
        model.addAttribute("modePetugas", true);
        model.addAttribute("bisaBatalkan", false);
        model.addAttribute("backUrl", "/petugas/laporan-bencana");
        return "laporan/DetailLaporan";
    }

    @PostMapping("/laporan-bencana/{id}/verifikasi")
    public String verifikasi(@PathVariable Integer id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.verifikasi(id, (String) s.getAttribute("loggedInEmail"));
        return "redirect:/petugas/laporan-terverifikasi/" + id;
    }

    @PostMapping("/laporan-bencana/{id}/tolak")
    public String tolak(@PathVariable Integer id, @RequestParam String catatanPenolakan, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.tolak(id, catatanPenolakan, (String) s.getAttribute("loggedInEmail"));
        return "redirect:/petugas/riwayat";
    }

    @GetMapping("/laporan-terverifikasi")
    public String listTerverifikasi(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftarLaporan", laporanService.listByStatus(StatusLaporan.terverifikasi));
        model.addAttribute("judulHalaman", "Laporan Terverifikasi");
        model.addAttribute("baseDetailUrl", "/petugas/laporan-terverifikasi/");
        model.addAttribute("backUrl", "/petugas/beranda");
        return "laporan/ListLaporan";
    }

    @GetMapping("/laporan-terverifikasi/{id}")
    public String detailTerverifikasi(@PathVariable Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("laporanBencana", laporanService.getById(id));
        model.addAttribute("laporanPenanganan", laporanService.getPenanganan(id));
        model.addAttribute("modePetugas", true);
        model.addAttribute("bisaBatalkan", false);
        model.addAttribute("backUrl", "/petugas/laporan-terverifikasi");
        return "laporan/DetailLaporan";
    }

    @PostMapping("/laporan-terverifikasi/{id}/tutup")
    public String tutup(@PathVariable Integer id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.tutup(id);
        return "redirect:/petugas/riwayat";
    }

    @GetMapping("/penanganan/{idLaporan}")
    public String formPenanganan(@PathVariable Integer idLaporan, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        LaporanBencana lb = laporanService.getById(idLaporan);
        LaporanPenangananBencana p = laporanService.getPenanganan(idLaporan);
        if (p == null) {
            p = LaporanPenangananBencana.builder()
                    .laporanBencana(lb)
                    .tanggal(LocalDate.now())
                    .korbanLuka(0)
                    .korbanMeninggal(0)
                    .korbanHilang(0)
                    .build();
        }
        model.addAttribute("laporanBencana", lb);
        model.addAttribute("penanganan", p);
        return "petugas/FormPenanganan";
    }

    @PostMapping("/penanganan/{idLaporan}")
    public String simpanPenanganan(@PathVariable Integer idLaporan,
                                   @RequestParam String deskripsi,
                                   @RequestParam int korbanLuka,
                                   @RequestParam int korbanMeninggal,
                                   @RequestParam int korbanHilang,
                                   @RequestParam(required = false) MultipartFile[] fotoFiles,
                                   HttpSession s) throws IOException {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.simpanPenanganan(
                idLaporan,
                (String) s.getAttribute("loggedInEmail"),
                deskripsi, korbanLuka, korbanMeninggal, korbanHilang, fotoFiles
        );
        return "redirect:/petugas/laporan-terverifikasi/" + idLaporan;
    }

    @GetMapping("/riwayat")
    public String riwayat(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftarLaporan", laporanService.listRiwayatPetugas());
        model.addAttribute("judulHalaman", "Riwayat Laporan (Ditolak & Ditutup)");
        model.addAttribute("baseDetailUrl", "/petugas/riwayat/");
        model.addAttribute("backUrl", "/petugas/beranda");
        return "laporan/ListLaporan";
    }

    @GetMapping("/riwayat/{id}")
    public String detailRiwayat(@PathVariable Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("laporanBencana", laporanService.getById(id));
        model.addAttribute("laporanPenanganan", laporanService.getPenanganan(id));
        model.addAttribute("modePetugas", true);
        model.addAttribute("bisaBatalkan", false);
        model.addAttribute("backUrl", "/petugas/riwayat");
        return "laporan/DetailLaporan";
    }

    @GetMapping("/pengumuman")
    public String listPengumuman(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftarPengumuman", pengumumanService.listSemua());
        model.addAttribute("modePetugas", true);
        model.addAttribute("backUrl", "/petugas/beranda");
        return "pengumuman/ListPengumuman";
    }

    @GetMapping("/pengumuman/{id}")
    public String detailPengumuman(@PathVariable Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("pengumuman", pengumumanService.getById(id));
        model.addAttribute("modePetugas", true);
        model.addAttribute("backUrl", "/petugas/pengumuman");
        return "pengumuman/DetailPengumuman";
    }

    @GetMapping("/pengumuman/baru")
    public String formPengumuman(HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "pengumuman/FormPengumuman";
    }

    @PostMapping("/pengumuman/baru")
    public String simpanPengumuman(@RequestParam String judul,
                                   @RequestParam String deskripsi,
                                   @RequestParam(required = false) MultipartFile[] fotoFiles,
                                   HttpSession s) throws IOException {
        if (bukanPetugas(s)) return "redirect:/login";
        pengumumanService.buat(judul, deskripsi, (String) s.getAttribute("loggedInEmail"), fotoFiles);
        return "redirect:/petugas/pengumuman";
    }

    @PostMapping("/pengumuman/{id}/toggle-status")
    public String togglePengumuman(@PathVariable Integer id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        pengumumanService.toggleStatus(id);
        return "redirect:/petugas/pengumuman";
    }
}