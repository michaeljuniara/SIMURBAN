package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.*;
import com.simurban.simurban.models.foto.Foto;
import com.simurban.simurban.models.laporan.LaporanBencana;
import com.simurban.simurban.models.orang.Petugas;
import com.simurban.simurban.models.orang.Warga;
import com.simurban.simurban.models.wilayah.Desa;
import com.simurban.simurban.repositories.orang.*;
import com.simurban.simurban.repositories.laporan.*;
import com.simurban.simurban.repositories.foto.FotoRepository;
import com.simurban.simurban.repositories.wilayah.DesaRepository;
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

        if (warga.getStatus_keaktifan() != StatusKeaktifan.aktif) {
            throw new AccessDeniedException("Akun Anda sedang dinonaktifkan");
        }

        Desa desa = desaRepository.findById(idDesa)
                .orElseThrow(() -> new RuntimeException("Desa tidak ditemukan"));

        
        boolean adaLaporanAktifSerupa = laporanRepository.findAll().stream()
                .anyMatch(l -> l.getId_desa().getId_desa().equals(idDesa)
                        && l.getTipe() == tipe
                        && (l.getStatus_laporan() == StatusLaporan.dikirim
                            || l.getStatus_laporan() == StatusLaporan.terverifikasi));

        if (adaLaporanAktifSerupa) {
            throw new IllegalStateException(
                    "Sudah ada laporan aktif untuk jenis bencana tersebut di desa yang dipilih."
            );
        }

        LaporanBencana laporan = LaporanBencana.builder()
                .judul(judul.trim())
                .tipe(tipe)
                .tingkat_keparahan(tingkatKeparahan)
                .deskripsi(deskripsi.trim())
                .nik(warga)
                .id_desa(desa)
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

        if (!laporan.getNik().getEmail().equals(emailWarga)) {
            throw new AccessDeniedException("Anda tidak berhak mengubah laporan milik warga lain");
        }
        if (laporan.getStatus_laporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Laporan yang sudah diproses tidak dapat diubah");
        }

        Desa desa = desaRepository.findById(idDesa)
                .orElseThrow(() -> new RuntimeException("Desa tidak ditemukan"));

        laporan.setJudul(judul.trim());
        laporan.setTipe(tipe);
        laporan.setTingkat_keparahan(tingkatKeparahan);
        laporan.setDeskripsi(deskripsi.trim());
        laporan.setId_desa(desa);

        List<String> paths = fileStorageService.simpanBanyakFoto(fotoTambahan, "bencana");
        for (String path : paths) {
            laporan.getFotoSet().add(Foto.builder().foto(path).build());
        }

        return laporanRepository.save(laporan);
    }

    @Transactional
    public void hapusLaporanWarga(Integer idLaporan, String emailWarga) {
        LaporanBencana laporan = ambilDetailLaporan(idLaporan);

        if (!laporan.getNik().getEmail().equals(emailWarga)) {
            throw new AccessDeniedException("Anda tidak berhak menghapus laporan milik warga lain");
        }
        if (laporan.getStatus_laporan() != StatusLaporan.dikirim) {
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

        if (laporan.getStatus_laporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Hanya laporan berstatus dikirim yang dapat diverifikasi");
        }

        laporan.setStatus_laporan(StatusLaporan.terverifikasi);
        laporan.setCatatan_penolakan(null);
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

        if (laporan.getStatus_laporan() != StatusLaporan.dikirim) {
            throw new IllegalStateException("Hanya laporan berstatus dikirim yang dapat ditolak");
        }

        laporan.setStatus_laporan(StatusLaporan.ditolak);
        laporan.setCatatan_penolakan(catatanPenolakan.trim());
        laporan.setPetugas(petugas);
        return laporanRepository.save(laporan);
    }

    @Transactional
    public LaporanBencana tutupLaporan(Integer idLaporan, String emailPetugas) {
        LaporanBencana laporan = ambilDetailLaporan(idLaporan);
        Petugas petugas = ambilPetugasAktif(emailPetugas);

        if (laporan.getStatus_laporan() != StatusLaporan.terverifikasi) {
            throw new IllegalStateException("Hanya laporan yang sudah terverifikasi yang dapat ditutup");
        }

        laporan.setStatus_laporan(StatusLaporan.ditutup);
        laporan.setPetugas(petugas);
        return laporanRepository.save(laporan);
    }
    private Petugas ambilPetugasAktif(String emailPetugas) {
        Petugas petugas = petugasRepository.findByEmail(emailPetugas)
                .orElseThrow(() -> new RuntimeException("Akun petugas tidak ditemukan"));

        if (petugas.getStatus_keaktifan() != StatusKeaktifan.aktif) {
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