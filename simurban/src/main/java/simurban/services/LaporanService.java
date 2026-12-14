package simurban.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import simurban.models.enums.*;
import simurban.models.foto.Foto;
import simurban.models.laporan.*;
import simurban.models.orang.*;
import simurban.repositories.laporan.*;
import simurban.repositories.orang.*;
import simurban.repositories.wilayah.DesaRepository;

import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;

@Service
public class LaporanService {

    @Autowired private LaporanBencanaRepository laporanRepo;
    @Autowired private LaporanPenangananBencanaRepository penangananRepo;
    @Autowired private WargaRepository wargaRepo;
    @Autowired private PetugasRepository petugasRepo;
    @Autowired private DesaRepository desaRepo;

    public record KeparahanItem(int totalKorban, int jumlahKasus, String tingkatKeparahan) {}

    public List<LaporanBencana> listByStatus(StatusLaporan status) {
        return laporanRepo.findByStatusLaporan(status);
    }

    public List<LaporanBencana> listRiwayatPetugas() {
        return laporanRepo.findByStatusLaporanIn(List.of(StatusLaporan.ditolak, StatusLaporan.ditutup));
    }

    public List<LaporanBencana> listByWargaEmail(String email) {
        Warga w = wargaRepo.findByEmail(email).orElseThrow();
        return laporanRepo.findByWargaNik(w.getNik());
    }

    public LaporanBencana getById(Integer id) {
        return laporanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Laporan bencana tidak ditemukan."));
    }

    public LaporanPenangananBencana getPenanganan(Integer idLaporan) {
        return penangananRepo.findByLaporanBencanaIdLaporanBencana(idLaporan).orElse(null);
    }

    public void kirimLaporan(String emailWarga, String idDesa, TipeBencana tipe,
                             LocalDate tanggal, LocalTime waktu, String deskripsi,
                             MultipartFile[] fotoFiles) throws IOException {
        boolean duplikat = laporanRepo.existsByDesaIdDesaAndTipeAndStatusLaporanIn(
                idDesa, tipe, List.of(StatusLaporan.dikirim, StatusLaporan.terverifikasi));
        if (duplikat) {
            throw new IllegalArgumentException("Laporan bencana tipe ini di desa tersebut masih aktif.");
        }

        LaporanBencana laporan = LaporanBencana.builder()
                .warga(wargaRepo.findByEmail(emailWarga).orElseThrow())
                .desa(desaRepo.findById(idDesa).orElseThrow())
                .tipe(tipe)
                .tanggal(tanggal)
                .waktu(waktu)
                .deskripsi(deskripsi.trim())
                .statusLaporan(StatusLaporan.dikirim)
                .build();

        simpanFileFoto(fotoFiles, "uploads/laporan", "/uploads/laporan/", laporan.getFotoSet());
        laporanRepo.save(laporan);
    }

    @Transactional
    public void batalkanLaporan(Integer idLaporan, String emailWarga) {
        LaporanBencana laporan = getById(idLaporan);
        if (!laporan.getWarga().getEmail().equalsIgnoreCase(emailWarga)) {
            throw new IllegalArgumentException("Anda tidak berhak membatalkan laporan ini.");
        }
        if (laporan.getStatusLaporan() != StatusLaporan.dikirim) {
            throw new IllegalArgumentException("Laporan hanya dapat dibatalkan selama statusnya masih dikirim.");
        }
        laporan.getFotoSet().clear();
        laporanRepo.delete(laporan);
    }

    public void verifikasi(Integer id, String emailPetugas) {
        LaporanBencana l = getById(id);
        l.setStatusLaporan(StatusLaporan.terverifikasi);
        l.setPetugas(petugasRepo.findByEmail(emailPetugas).orElseThrow());
        laporanRepo.save(l);
    }

    public void tolak(Integer id, String catatan, String emailPetugas) {
        LaporanBencana l = getById(id);
        l.setStatusLaporan(StatusLaporan.ditolak);
        l.setCatatanPenolakan(catatan.trim());
        l.setPetugas(petugasRepo.findByEmail(emailPetugas).orElseThrow());
        laporanRepo.save(l);
    }

    public void tutup(Integer id) {
        LaporanBencana l = getById(id);
        l.setStatusLaporan(StatusLaporan.ditutup);
        laporanRepo.save(l);
    }

    @Transactional
    public void simpanPenanganan(Integer idLaporan, String emailPetugas, String deskripsi,
                                 int luka, int meninggal, int hilang,
                                 MultipartFile[] fotoFiles) throws IOException {
        LaporanPenangananBencana p = penangananRepo.findByLaporanBencanaIdLaporanBencana(idLaporan)
                .orElse(LaporanPenangananBencana.builder()
                        .laporanBencana(getById(idLaporan))
                        .petugas(petugasRepo.findByEmail(emailPetugas).orElseThrow())
                        .tanggal(LocalDate.now())
                        .build());
        p.setDeskripsi(deskripsi.trim());
        p.setKorbanLuka(luka);
        p.setKorbanMeninggal(meninggal);
        p.setKorbanHilang(hilang);

        simpanFileFoto(fotoFiles, "uploads/penanganan", "/uploads/penanganan/", p.getFotoSet());
        penangananRepo.save(p);
    }

    private void simpanFileFoto(MultipartFile[] fotoFiles, String folderTujuan, String urlPrefix,
                                Set<Foto> targetSet) throws IOException {
        if (fotoFiles == null) return;
        Path dir = Paths.get(folderTujuan);
        Files.createDirectories(dir);
        for (MultipartFile f : fotoFiles) {
            if (!f.isEmpty()) {
                String originalName = f.getOriginalFilename() != null
                        ? Paths.get(f.getOriginalFilename()).getFileName().toString()
                        : "foto.jpg";
                String name = UUID.randomUUID() + "_" + originalName;
                Files.copy(f.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                targetSet.add(Foto.builder().foto(urlPrefix + name).build());
            }
        }
    }

    @Transactional(readOnly = true)
    public Map<String, KeparahanItem> getKeparahanMap() {
        Map<String, Integer> korban = new HashMap<>();
        Map<String, Integer> kasus = new HashMap<>();

        for (LaporanPenangananBencana p : penangananRepo.findAll()) {
            if (p.getLaporanBencana().getStatusLaporan() == StatusLaporan.terverifikasi) {
                String idProv = p.getLaporanBencana().getDesa().getKecamatan().getKabupaten().getProvinsi().getIdProvinsi().trim();
                int total = p.getKorbanLuka() + p.getKorbanMeninggal() + p.getKorbanHilang();
                korban.merge(idProv, total, Integer::sum);
                kasus.merge(idProv, 1, Integer::sum);
            }
        }

        Map<String, KeparahanItem> hasil = new HashMap<>();
        korban.forEach((idProv, total) -> {
            String level;
            if (total > 50) {
                level = "berat";
            } else if (total > 10) {
                level = "sedang";
            } else if (total > 0) {
                level = "ringan";
            } else {
                level = "aman";
            }
            hasil.put(idProv, new KeparahanItem(total, kasus.getOrDefault(idProv, 1), level));
        });
        return hasil;
    }
}