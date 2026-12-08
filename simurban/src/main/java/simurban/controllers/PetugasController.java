package simurban.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import simurban.models.enums.StatusLaporan;
import simurban.models.enums.StatusPengumuman;
import simurban.services.LaporanBencanaService;
import simurban.services.LaporanPenangananBencanaService;
import simurban.services.PengumumanService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PetugasController {
    private final LaporanBencanaService laporanService;
    private final LaporanPenangananBencanaService laporanPenangananService;
    private final PengumumanService pengumumanService;

    public PetugasController(LaporanBencanaService laporanService, LaporanPenangananBencanaService laporanPenangananService, PengumumanService pengumumanService) {
        this.laporanService = laporanService;
        this.laporanPenangananService = laporanPenangananService;
        this.pengumumanService = pengumumanService;
    }

    private boolean bukanPetugas(HttpSession s) {
        return !Sesi.role(s, "petugas");
    }

    @GetMapping({ "/petugas", "/petugas/beranda" })
    public String berandaPetugas(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("korbanHilangMap", laporanPenangananService.ambilTotalKorbanPerProvinsi());
        return "petugas/Beranda";
    }

    //laporan bencana masuk

    @GetMapping("/petugas/laporan-bencana")
    public String daftarMasuk(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanByStatus(StatusLaporan.dikirim));
        model.addAttribute("judulHalaman", "Laporan Bencana Masuk");
        model.addAttribute("urlDetail", "/petugas/laporan-bencana/");
        return "petugas/DaftarLaporan";
    }

    @GetMapping({ "/petugas/laporan-bencana/{id}", "/petugas/detail-laporan" })
    public String detailMasuk(@PathVariable(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        }
        return "petugas/DetailLaporan";
    }

    @GetMapping("/petugas/verifikasi-laporan")
    public String konfirmasiVerifikasi(@RequestParam(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        }
        return "petugas/VerifikasiLaporan";
    }

    @GetMapping("/petugas/tolak-laporan")
    public String konfirmasiTolak(@RequestParam(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        }
        return "petugas/TolakLaporan";
    }

    @PostMapping("/petugas/laporan/{id}/verifikasi")
    public String verifikasi(@PathVariable int id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.verifikasiLaporan(id, Sesi.email(s));
        return "redirect:/petugas/laporan-terverifikasi";
    }

    @PostMapping("/petugas/laporan/{id}/tolak")
    public String tolak(@PathVariable int id, @RequestParam(defaultValue = "Laporan ditolak oleh petugas") String catatan_penolakan,
                        HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.tolakLaporan(id, Sesi.email(s), catatan_penolakan);
        return "redirect:/petugas/laporan-bencana";
    }

    //laporan terverifikasi

    @GetMapping("/petugas/laporan-terverifikasi")
    public String daftarTerverifikasi(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanByStatus(StatusLaporan.terverifikasi));
        model.addAttribute("judulHalaman", "Laporan Terverifikasi");
        model.addAttribute("urlDetail", "/petugas/laporan-terverifikasi/");
        return "petugas/DaftarLaporan";
    }

    @GetMapping({ "/petugas/laporan-terverifikasi/{id}", "/petugas/detail-laporan-terverivikasi" })
    public String detailTerverifikasi(@PathVariable(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        }
        return "petugas/DetailLaporanTerverifikasi";
    }

    //laporan penanganan

    @GetMapping("/petugas/laporan-penanganan")
    public String daftarPenanganan(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftar", laporanService.ambilLaporanByStatus(StatusLaporan.terverifikasi));
        return "petugas/LaporanPenanganan";
    }

    @GetMapping("/petugas/laporan-penanganan/{id}")
    public String detailPenanganan(@PathVariable int id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        model.addAttribute("penanganan", laporanPenangananService.ambilPenangananByIdLaporan(id).orElse(null));
        return "petugas/LaporanPenanganan";
    }

    @GetMapping("/petugas/form-laporan-penanganan")
    public String formPenanganan(@RequestParam(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("laporan", laporanService.ambilDetailLaporan(id));
        }
        return "petugas/FormLaporanPenanganan";
    }

    @PostMapping("/petugas/laporan-penanganan")
    public String simpanPenanganan(@RequestParam int id_laporan_bencana, @RequestParam String deskripsi,
                                    @RequestParam(required = false) LocalDate tanggal, @RequestParam(defaultValue = "0") int korban_luka,
                                    @RequestParam(defaultValue = "0") int korban_meninggal, @RequestParam(defaultValue = "0") int korban_hilang,
                                    @RequestParam(value = "foto_pendukung", required = false) List<MultipartFile> foto, @RequestParam(defaultValue = "false") boolean tutup_laporan,
                                    HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanPenangananService.buatPenanganan(
                id_laporan_bencana, Sesi.email(s),
                tanggal != null ? tanggal : LocalDate.now(),
                deskripsi, korban_luka, korban_meninggal, korban_hilang,
                foto, tutup_laporan
        );
        return "redirect:/petugas/konfirmasi-terkirim";
    }

    @PostMapping("/petugas/laporan-penanganan/{id}/edit")
    public String editPenanganan(@PathVariable int id, @RequestParam String deskripsi,
                                 @RequestParam(required = false) LocalDate tanggal, @RequestParam(defaultValue = "0") int korban_luka,
                                 @RequestParam(defaultValue = "0") int korban_meninggal, @RequestParam(defaultValue = "0") int korban_hilang,
                                 @RequestParam(value = "foto_pendukung", required = false) List<MultipartFile> foto, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanPenangananService.editPenanganan(
                id, Sesi.email(s), tanggal, deskripsi,
                korban_luka, korban_meninggal, korban_hilang, foto
        );
        return "redirect:/petugas/konfirmasi-terkirim";
    }

    @GetMapping("/petugas/konfirmasi-terkirim")
    public String konfirmasiTerkirim(HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        return "petugas/KonfirmasiTerkirim";
    }

    @PostMapping("/petugas/laporan/{id}/tutup")
    public String tutup(@PathVariable int id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        laporanService.tutupLaporan(id, Sesi.email(s));
        return "redirect:/petugas/laporan-penanganan";
    }

    //pengumuman

    @GetMapping("/petugas/pengumuman")
    public String pengumuman(HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        model.addAttribute("daftar", pengumumanService.ambilSemuaPengumuman());
        return "petugas/Pengumuman";
    }

    @GetMapping({ "/petugas/pengumuman/{id}", "/petugas/detail-pengumuman" })
    public String detailPengumuman(@PathVariable(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("pengumuman", pengumumanService.ambilDetailPengumuman(id));
        }
        return "petugas/DetailPengumuman";
    }

    @GetMapping({ "/petugas/pengumuman/{id}/edit", "/petugas/edit-detail-pengumuman" })
    public String editDetailPengumuman(@PathVariable(required = false) Integer id, HttpSession s, Model model) {
        if (bukanPetugas(s)) return "redirect:/login";
        if (id != null) {
            model.addAttribute("id", id);
            model.addAttribute("pengumuman", pengumumanService.ambilDetailPengumuman(id));
        }
        return "petugas/EditDetailPengumuman";
    }

    @PostMapping("/petugas/pengumuman")
    public String buatPengumuman(@RequestParam String judul, @RequestParam String deskripsi,
            @RequestParam(value = "foto", required = false) List<MultipartFile> foto, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        pengumumanService.buatPengumuman(Sesi.email(s), judul, deskripsi, foto);
        return "redirect:/petugas/pengumuman";
    }

    @PostMapping("/petugas/pengumuman/{id}/edit")
    public String simpanEditPengumuman(@PathVariable int id, @RequestParam String judul, @RequestParam String deskripsi,
                                       @RequestParam(required = false) StatusPengumuman status,
                                       @RequestParam(value = "foto", required = false) List<MultipartFile> foto, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        pengumumanService.editPengumuman(id, Sesi.email(s), judul, deskripsi, status, foto);
        return "redirect:/petugas/pengumuman";
    }

    @PostMapping("/petugas/pengumuman/{id}/status")
    public String ubahStatusPengumuman(@PathVariable int id, @RequestParam StatusPengumuman status, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        pengumumanService.ubahStatusPengumuman(id, Sesi.email(s), status);
        return "redirect:/petugas/pengumuman";
    }

    @PostMapping("/petugas/pengumuman/{id}/hapus")
    public String hapusPengumuman(@PathVariable int id, HttpSession s) {
        if (bukanPetugas(s)) return "redirect:/login";
        pengumumanService.hapusPengumuman(id, Sesi.email(s));
        return "redirect:/petugas/pengumuman";
    }
}