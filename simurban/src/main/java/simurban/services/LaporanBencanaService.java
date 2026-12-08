package simurban.services;

import simurban.models.enums.*;
import simurban.models.foto.Foto;
import simurban.models.laporan.LaporanBencana;
import simurban.models.orang.Petugas;
import simurban.models.orang.Warga;
import simurban.models.wilayah.Desa;
import simurban.repositories.orang.*;
import simurban.repositories.laporan.*;
import simurban.repositories.foto.FotoRepository;
import simurban.repositories.wilayah.DesaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LaporanBencanaService {

    private final LaporanBencanaRepository laporanRepository;
    private final WargaRepository wargaRepository;
    private final PetugasRepository petugasRepository;
    private final DesaRepository desaRepository;
    private final FotoRepository fotoRepository;
    private final FileStorageService fileStorageService;

    // ==================== READ ====================

    @Transactional(readOnly = true)
    public List<LaporanBencana> ambilSemuaLaporan() {
        return laporanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public LaporanBencana ambilDetailLaporan(Integer idLaporan) {
        return laporanRepository.findById(idLaporan)
                .orElseThrow(() -> new RuntimeException("Laporan bencana tidak ditemukan"));
    }

    @Transactional(readOnly = true)
    public List<LaporanBencana> ambilLaporanMilikWarga(String emailWarga) {
        Warga warga = wargaRepository.findByEmail(emailWarga)
                .orElseThrow(() -> new RuntimeException("Data warga tidak ditemukan"));
        return laporanRepository.findByNikWarga(warga.getNik());
    }

    @Transactional(readOnly = true)
    public List<LaporanBencana> ambilLaporanByStatus(StatusLaporan status) {
        return laporanRepository.findByStatusLaporan(status);
    }

    // Warga

    @Transactional
    public LaporanBencana buatLaporan(String emailWarga, String idDesa, String judul,
                                      TipeBencana tipe, TingkatKeparahanBencana tingkatKeparahan,
                                      String deskripsi, List<MultipartFile> fileFoto) {
        Warga warga = wargaRepository.findByEmail(emailWarga)
                .orElseThrow(() -> new RuntimeException("Akun warga tidak ditemukan"));

        if (warga.getStatusKeaktifan() != StatusKeaktifan.aktif) {
            throw new AccessDeniedException("Akun Anda sedang dinonaktifkan");
        }

        Desa desa = desaRepository.findById(idDesa)
                .orElseThrow(() -> new RuntimeException("Desa tidak ditemukan"));

        
        boolean adaLaporanAktifSerupa = laporanRepository.findAll().stream()
                .anyMatch(l -> l.getDesa().getIdDesa().equals(idDesa)
                        && l.getTipe() == tipe
                        && (l.getStatusLaporan() == StatusLaporan.dikirim
                            || l.getStatusLaporan() == StatusLaporan.terverifikasi));

        if (adaLaporanAktifSerupa) {
            throw new IllegalStateException(
                    "Sudah ada laporan aktif untuk jenis bencana tersebut di desa yang dipilih."
            );
        }

        LaporanBencana laporan = LaporanBencana.builder()
                .judul(judul.trim())
                .tipe(tipe)
                .tingkatKeparahan(tingkatKeparahan)
                .deskripsi(deskripsi.trim())
                .warga(warga)
                .desa(desa)
                .build();

        List<String> paths = fileStorageService.simpanBanyakFoto(fileFoto, "bencana");
        for (String path : paths) {
            laporan.getFotoSet().add(Foto.builder().foto(path).build());
        }

        return laporanRepository.save(laporan);
    }

    @Transactional
    public LaporanBencana editLaporanWarga(Integer idLaporan, String emailWarga, String idDesa,
                                           String judul, TipeBencana tipe,
                                           TingkatKeparahanBencana tingkatKeparahan,
                                           String deskripsi, List<MultipartFile> fotoTambahan) {
        LaporanBencana laporan = ambilDetailLaporan(idLaporan);

        if (!laporan.getWarga().getEmail().equals(emailWarga)) {
            throw new AccessDeniedException("Anda tidak berhak mengubah laporan milik warga lain");
        }
        if (laporan.getStatusLaporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Laporan yang sudah diproses tidak dapat diubah");
        }

        Desa desa = desaRepository.findById(idDesa)
                .orElseThrow(() -> new RuntimeException("Desa tidak ditemukan"));

        laporan.setJudul(judul.trim());
        laporan.setTipe(tipe);
        laporan.setTingkatKeparahan(tingkatKeparahan);
        laporan.setDeskripsi(deskripsi.trim());
        laporan.setDesa(desa);

        List<String> paths = fileStorageService.simpanBanyakFoto(fotoTambahan, "bencana");
        for (String path : paths) {
            laporan.getFotoSet().add(Foto.builder().foto(path).build());
        }

        return laporanRepository.save(laporan);
    }

    @Transactional
    public void hapusLaporanWarga(Integer idLaporan, String emailWarga) {
        LaporanBencana laporan = ambilDetailLaporan(idLaporan);

        if (!laporan.getWarga().getEmail().equals(emailWarga)) {
            throw new AccessDeniedException("Anda tidak berhak menghapus laporan milik warga lain");
        }
        if (laporan.getStatusLaporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Laporan yang sudah diproses tidak dapat dihapus");
        }

        bersihkanFotoLaporan(laporan.getFotoSet());
        laporanRepository.delete(laporan);
    }

    // Petugas

    @Transactional
    public LaporanBencana verifikasiLaporan(Integer idLaporan, String emailPetugas) {
        LaporanBencana laporan = ambilDetailLaporan(idLaporan);
        Petugas petugas = ambilPetugasAktif(emailPetugas);

        if (laporan.getStatusLaporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Hanya laporan berstatus dikirim yang dapat diverifikasi");
        }

        laporan.setStatusLaporan(StatusLaporan.terverifikasi);
        laporan.setCatatanPenolakan(null);
        laporan.setPetugas(petugas);
        return laporanRepository.save(laporan);
    }

    @Transactional
    public LaporanBencana tolakLaporan(Integer idLaporan, String emailPetugas, String catatanPenolakan) {
        if (catatanPenolakan == null || catatanPenolakan.trim().isEmpty()) {
            throw new IllegalArgumentException("Catatan penolakan wajib diisi saat menolak laporan");
        }

        LaporanBencana laporan = ambilDetailLaporan(idLaporan);
        Petugas petugas = ambilPetugasAktif(emailPetugas);

        if (laporan.getStatusLaporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Hanya laporan berstatus dikirim yang dapat ditolak");
        }

        laporan.setStatusLaporan(StatusLaporan.ditolak);
        laporan.setCatatanPenolakan(catatanPenolakan.trim());
        laporan.setPetugas(petugas);
        return laporanRepository.save(laporan);
    }

    @Transactional
    public LaporanBencana tutupLaporan(Integer idLaporan, String emailPetugas) {
        LaporanBencana laporan = ambilDetailLaporan(idLaporan);
        Petugas petugas = ambilPetugasAktif(emailPetugas);

        if (laporan.getStatusLaporan() != StatusLaporan.terverifikasi) {
            throw new IllegalStateException("Hanya laporan yang sudah terverifikasi yang dapat ditutup");
        }

        laporan.setStatusLaporan(StatusLaporan.ditutup);
        laporan.setPetugas(petugas);
        return laporanRepository.save(laporan);
    }
    private Petugas ambilPetugasAktif(String emailPetugas) {
        Petugas petugas = petugasRepository.findByEmail(emailPetugas)
                .orElseThrow(() -> new RuntimeException("Akun petugas tidak ditemukan"));

        if (petugas.getStatusKeaktifan() != StatusKeaktifan.aktif) {
            throw new RuntimeException("Akun petugas sedang dinonaktifkan");
        }
        return petugas;
    }
    private void bersihkanFotoLaporan(Set<Foto> fotoSet) {
        if (fotoSet == null || fotoSet.isEmpty()) {
            return;
        }
        for (Foto foto : fotoSet) {
            fileStorageService.hapusFileFisik(foto.getFoto());
        }
        List<Foto> untukDihapus = List.copyOf(fotoSet);
        fotoSet.clear();
        fotoRepository.deleteAll(untukDihapus);
    }   
}