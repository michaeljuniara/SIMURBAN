package simurban.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import simurban.models.enums.StatusPengumuman;
import simurban.models.foto.Foto;
import simurban.models.laporan.Pengumuman;
import simurban.repositories.laporan.PengumumanRepository;
import simurban.repositories.orang.PetugasRepository;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PengumumanService {

    @Autowired private PengumumanRepository pengumumanRepo;
    @Autowired private PetugasRepository petugasRepo;

    public List<Pengumuman> listAktif() {
        return pengumumanRepo.findByStatusPengumuman(StatusPengumuman.aktif);
    }

    public List<Pengumuman> listSemua() {
        return pengumumanRepo.findAll();
    }

    public Pengumuman getById(Integer id) {
        return pengumumanRepo.findById(id).orElseThrow();
    }

    @Transactional
    public void buat(String judul, String deskripsi, String emailPetugas,
                     MultipartFile[] fotoFiles) throws IOException {
        Pengumuman pengumuman = Pengumuman.builder()
                .judul(judul.trim())
                .deskripsi(deskripsi.trim())
                .tanggal(LocalDate.now())
                .statusPengumuman(StatusPengumuman.aktif)
                .petugas(petugasRepo.findByEmail(emailPetugas).orElseThrow())
                .build();

        if (fotoFiles != null) {
            Path dir = Paths.get("uploads/pengumuman");
            Files.createDirectories(dir);
            for (MultipartFile f : fotoFiles) {
                if (!f.isEmpty()) {
                    String originalName = f.getOriginalFilename() != null
                            ? Paths.get(f.getOriginalFilename()).getFileName().toString()
                            : "foto.jpg";
                    String name = UUID.randomUUID() + "_" + originalName;
                    Files.copy(f.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                    pengumuman.getFotoSet().add(Foto.builder().foto("/uploads/pengumuman/" + name).build());
                }
            }
        }

        pengumumanRepo.save(pengumuman);
    }

    public void toggleStatus(Integer id) {
        Pengumuman p = getById(id);
        p.setStatusPengumuman(p.getStatusPengumuman() == StatusPengumuman.aktif
                ? StatusPengumuman.arsip : StatusPengumuman.aktif);
        pengumumanRepo.save(p);
    }
}