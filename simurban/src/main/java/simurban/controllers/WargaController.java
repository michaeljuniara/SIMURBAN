package simurban.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import simurban.models.enums.StatusLaporan;
import simurban.models.enums.TipeBencana;
import simurban.models.enums.TingkatKeparahanBencana;
import simurban.services.LaporanBencanaService;
import simurban.services.LaporanPenangananBencanaService;

import jakarta.servlet.http.HttpSession;

@Controller
public class WargaController {
    private final LaporanBencanaService laporanService;
    private final LaporanPenangananBencanaService laporanPenangananService;

    public WargaController(LaporanBencanaService laporanService, LaporanPenangananBencanaService laporanPenangananService) {
        this.laporanService = laporanService;
        this.laporanPenangananService = laporanPenangananService;
    }

    @GetMapping({ "/warga", "/warga/beranda" })
    public String berandaWarga(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanPerProvinsi());
        return "warga/Beranda";
    }

    @GetMapping("/warga/profil")
    public String profilWarga(HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/Profil";
    }

    @GetMapping("/warga/edit-profil")
    public String editProfilWarga(HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/EditProfil";
    }

    //melakukan pelaporan bencana
    @GetMapping("/warga/lapor-bencana")
    public String formLapor(HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        return "warga/LaporBencana";
    }

    @PostMapping("/warga/lapor-bencana")
    public String kirimLapor(@RequestParam String judul, @RequestParam TipeBencana tipe, @RequestParam String deskripsi,
                            @RequestParam TingkatKeparahanBencana tingkat_keparahan, @RequestParam String id_desa,
                            @RequestParam(value = "foto", required = false) List<MultipartFile> foto, HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        try {
            laporanService.buatLaporan(Sesi.email(s), id_desa, judul, tipe, tingkat_keparahan, deskripsi, foto);
            return "redirect:/warga/riwayat-laporan";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "warga/LaporBencana";
        }
    }

    //menampilkan riwayat laporan milik warga yang login
    @GetMapping("/warga/riwayat-laporan")
    public String riwayat(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanMilikWarga(Sesi.email(s)));
        return "warga/RiwayatLaporan";
    }

    @GetMapping("/warga/edit-detail-laporan")
    public String editDetailLaporan(@RequestParam(required = false) Integer id, HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        }
        return "warga/EditDetailLaporan";
    }

    @PostMapping("/warga/edit-detail-laporan/{id}")
    public String simpanEditLaporan(@PathVariable Integer id, @RequestParam String id_desa, @RequestParam String judul,
                                    @RequestParam TipeBencana tipe, @RequestParam TingkatKeparahanBencana tingkat_keparahan,
                                    @RequestParam String deskripsi, @RequestParam(value = "foto", required = false) List<MultipartFile> foto,
                                    HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        try {
            laporanService.editLaporanWarga(id, Sesi.email(s), id_desa, judul, tipe, tingkat_keparahan, deskripsi, foto);
            return "redirect:/warga/riwayat-laporan";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
            return "warga/EditDetailLaporan";
        }
    }

    @PostMapping("/warga/laporan/{id}/hapus")
    public String hapusLaporan(@PathVariable Integer id, HttpSession s) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        laporanService.hapusLaporanWarga(id, Sesi.email(s));
        return "redirect:/warga/riwayat-laporan";
    }

    //menampilkan semua laporan yang sudah diverifikasi
    @GetMapping("/warga/laporan-terverifikasi")
    public String terverifikasi(HttpSession s, Model model) {
        if (!Sesi.role(s, "warga")) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanByStatus(StatusLaporan.terverifikasi));
        return "warga/LaporanTerverifikasi";
    }
}