package simurban.controllers;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import simurban.models.enums.StatusLaporan;
import simurban.models.enums.TipeBencana;
import simurban.models.laporan.LaporanBencana;
import simurban.services.LaporanService;
import simurban.services.PengumumanService;
import simurban.services.WilayahService;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
public class WargaController {

    @Autowired private LaporanService laporanService;
    @Autowired private PengumumanService pengumumanService;
    @Autowired private WilayahService wilayahService;

    @GetMapping("/laporan-terverifikasi")
    public String listTerverifikasi(Model model) {
        model.addAttribute("daftarLaporan", laporanService.listByStatus(StatusLaporan.terverifikasi));
        model.addAttribute("judulHalaman", "Laporan Terverifikasi");
        model.addAttribute("baseDetailUrl", "/laporan-terverifikasi/");
        model.addAttribute("backUrl", "/");
        return "laporan/ListLaporan";
    }

    @GetMapping("/laporan-terverifikasi/{id}")
    public String detailTerverifikasi(@PathVariable Integer id, Model model) {
        model.addAttribute("laporanBencana", laporanService.getById(id));
        model.addAttribute("laporanPenanganan", laporanService.getPenanganan(id));
        model.addAttribute("modePetugas", false);
        model.addAttribute("bisaBatalkan", false);
        model.addAttribute("backUrl", "/laporan-terverifikasi");
        return "laporan/DetailLaporan";
    }

    @GetMapping("/pengumuman")
    public String listPengumuman(Model model) {
        model.addAttribute("daftarPengumuman", pengumumanService.listAktif());
        model.addAttribute("modePetugas", false);
        model.addAttribute("backUrl", "/");
        return "pengumuman/ListPengumuman";
    }

    @GetMapping("/pengumuman/{id}")
    public String detailPengumuman(@PathVariable Integer id, Model model) {
        model.addAttribute("pengumuman", pengumumanService.getById(id));
        model.addAttribute("modePetugas", false);
        model.addAttribute("backUrl", "/pengumuman");
        return "pengumuman/DetailPengumuman";
    }

    @GetMapping("/warga/lapor")
    public String formLapor(HttpSession session, Model model) {
        if (!"WARGA".equals(session.getAttribute("loggedInRole"))) return "redirect:/login";
        model.addAttribute("daftarProvinsi", wilayahService.allProvinsi());
        model.addAttribute("daftarTipeBencana", TipeBencana.values());
        model.addAttribute("tanggalDefault", LocalDate.now());
        model.addAttribute("waktuDefault", LocalTime.now().withSecond(0).withNano(0));
        return "warga/FormLaporBencana";
    }

    @PostMapping("/warga/lapor")
    public String kirimLapor(@RequestParam String idDesa, @RequestParam TipeBencana tipe,
                             @RequestParam LocalDate tanggal, @RequestParam LocalTime waktu,
                             @RequestParam String deskripsi,
                             @RequestParam(required = false) MultipartFile[] fotoFiles,
                             HttpSession session, RedirectAttributes ra) throws Exception {
        if (!"WARGA".equals(session.getAttribute("loggedInRole"))) return "redirect:/login";
        try {
            laporanService.kirimLaporan(
                    (String) session.getAttribute("loggedInEmail"),
                    idDesa, tipe, tanggal, waktu, deskripsi, fotoFiles
            );
            ra.addFlashAttribute("successMessage", "Laporan bencana berhasil dikirim.");
            return "redirect:/warga/riwayat";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/warga/lapor";
        }
    }

    @GetMapping("/warga/riwayat")
    public String riwayat(HttpSession session, Model model) {
        if (!"WARGA".equals(session.getAttribute("loggedInRole"))) return "redirect:/login";
        String email = (String) session.getAttribute("loggedInEmail");
        model.addAttribute("daftarLaporan", laporanService.listByWargaEmail(email));
        model.addAttribute("judulHalaman", "Riwayat Laporan Saya");
        model.addAttribute("baseDetailUrl", "/warga/riwayat/");
        model.addAttribute("modeRiwayatWarga", true);
        model.addAttribute("backUrl", "/");
        return "laporan/ListLaporan";
    }

    @GetMapping("/warga/riwayat/{id}")
    public String detailRiwayat(@PathVariable Integer id, HttpSession session, Model model, RedirectAttributes ra) {
        if (!"WARGA".equals(session.getAttribute("loggedInRole"))) return "redirect:/login";
        String email = (String) session.getAttribute("loggedInEmail");
        try {
            LaporanBencana laporan = laporanService.getById(id);
            if (!laporan.getWarga().getEmail().equalsIgnoreCase(email)) {
                ra.addFlashAttribute("errorMessage", "Anda tidak memiliki akses ke laporan tersebut.");
                return "redirect:/warga/riwayat";
            }
            model.addAttribute("laporanBencana", laporan);
            model.addAttribute("laporanPenanganan", laporanService.getPenanganan(id));
            model.addAttribute("modePetugas", false);
            model.addAttribute("bisaBatalkan", laporan.getStatusLaporan() == StatusLaporan.dikirim);
            model.addAttribute("backUrl", "/warga/riwayat");
            return "laporan/DetailLaporan";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/warga/riwayat";
        }
    }

    @PostMapping("/warga/riwayat/{id}/batal")
    public String batalkanLaporan(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        if (!"WARGA".equals(session.getAttribute("loggedInRole"))) return "redirect:/login";
        String email = (String) session.getAttribute("loggedInEmail");
        try {
            laporanService.batalkanLaporan(id, email);
            ra.addFlashAttribute("successMessage", "Laporan berhasil dibatalkan.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/warga/riwayat";
    }
}