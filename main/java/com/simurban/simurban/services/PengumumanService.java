package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.enums.StatusPengumuman;
import com.simurban.simurban.models.foto.Foto;
import com.simurban.simurban.models.laporan.Pengumuman;
import com.simurban.simurban.models.orang.Petugas;
import com.simurban.simurban.repositories.foto.FotoRepository;
import com.simurban.simurban.repositories.laporan.PengumumanRepository;
import com.simurban.simurban.repositories.orang.PetugasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PengumumanService {

    private final PengumumanRepository pengumumanRepository;
    private final FotoRepository fotoRepository;
    private final FileStorageService fileStorageService;
    private final PetugasRepository petugasRepository;

    // Metode Ambil
    @Transactional(readOnly = true)
    public List<Pengumuman> ambilPengumumanAktif() {
        return pengumumanRepository.findByStatusPengumuman(StatusPengumuman.aktif);
    }

    @Transactional(readOnly = true)
    public List<Pengumuman> ambilSemuaPengumuman() {
        return pengumumanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pengumuman ambilDetailPengumuman(Integer idPengumuman) {
        return pengumumanRepository.findById(idPengumuman)
                .orElseThrow(() -> new RuntimeException("Pengumuman tidak ditemukan"));
    }

    // CRUD Petugas

    @Transactional
    public Pengumuman buatPengumuman(String emailPetugas, String judul, String deskripsi,
                                     List<MultipartFile> fileFoto) {
        Petugas petugas = ambilPetugasAktif(emailPetugas);

        Pengumuman pengumuman = Pengumuman.builder()
                .judul(judul.trim())
                .tanggal(LocalDate.now())
                .deskripsi(deskripsi.trim())
                .status_pengumuman(StatusPengumuman.aktif)
                .petugas(petugas)
                .build();

        List<String> paths = fileStorageService.simpanBanyakFoto(fileFoto, "pengumuman");
        for (String path : paths) {
            pengumuman.getFotoSet().add(Foto.builder().foto(path).build());
        }

        return pengumumanRepository.save(pengumuman);
    }

    @Transactional
    public Pengumuman editPengumuman(Integer idPengumuman, String emailPetugas, String judul,
                                     String deskripsi, StatusPengumuman status,
                                     List<MultipartFile> fotoTambahan) {
        Petugas petugas = ambilPetugasAktif(emailPetugas);
        Pengumuman pengumuman = ambilDetailPengumuman(idPengumuman);

        pengumuman.setJudul(judul.trim());
        pengumuman.setDeskripsi(deskripsi.trim());
        pengumuman.setPetugas(petugas);
        if (status != null) {
            pengumuman.setStatus_pengumuman(status);
        }

        List<String> paths = fileStorageService.simpanBanyakFoto(fotoTambahan, "pengumuman");
        for (String path : paths) {
            pengumuman.getFotoSet().add(Foto.builder().foto(path).build());
        }

        return pengumumanRepository.save(pengumuman);
    }

    @Transactional
    public Pengumuman ubahStatusPengumuman(Integer idPengumuman, String emailPetugas,
                                           StatusPengumuman statusBaru) {
        ambilPetugasAktif(emailPetugas);
        Pengumuman pengumuman = ambilDetailPengumuman(idPengumuman);
        pengumuman.setStatus_pengumuman(statusBaru);
        return pengumumanRepository.save(pengumuman);
    }

    @Transactional
    public void hapusPengumuman(Integer idPengumuman, String emailPetugas) {
        ambilPetugasAktif(emailPetugas);
        Pengumuman pengumuman = ambilDetailPengumuman(idPengumuman);

        for (Foto foto : pengumuman.getFotoSet()) {
            fileStorageService.hapusFileFisik(foto.getFoto());
        }
        List<Foto> untukDihapus = List.copyOf(pengumuman.getFotoSet());
        pengumuman.getFotoSet().clear();
        fotoRepository.deleteAll(untukDihapus);

        pengumumanRepository.delete(pengumuman);
    }

    private Petugas ambilPetugasAktif(String emailPetugas) {
        Petugas petugas = petugasRepository.findByEmail(emailPetugas)
                .orElseThrow(() -> new RuntimeException("Akun petugas tidak ditemukan"));

        if (petugas.getStatus_keaktifan() != StatusKeaktifan.aktif) {
            throw new RuntimeException("Akun petugas sedang dinonaktifkan");
        }
        return petugas;
    }
}