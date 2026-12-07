package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.enums.StatusLaporan;
import com.simurban.simurban.models.foto.Foto;
import com.simurban.simurban.models.laporan.LaporanBencana;
import com.simurban.simurban.models.laporan.LaporanPenangananBencana;
import com.simurban.simurban.models.orang.Petugas;
import com.simurban.simurban.repositories.laporan.LaporanBencanaRepository;
import com.simurban.simurban.repositories.laporan.LaporanPenangananBencanaRepository;
import com.simurban.simurban.repositories.orang.PetugasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LaporanPenangananBencanaService {

    private final LaporanPenangananBencanaRepository penangananRepository;
    private final LaporanBencanaRepository laporanBencanaRepository;
    private final PetugasRepository petugasRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public Optional<LaporanPenangananBencana> ambilPenangananByIdLaporan(Integer idLaporanBencana) {
        return penangananRepository.findByIdLaporanBencana(idLaporanBencana);
    }

    @Transactional(readOnly = true)
    public LaporanPenangananBencana ambilDetailPenanganan(Integer idPenanganan) {
        return penangananRepository.findById(idPenanganan)
                .orElseThrow(() -> new RuntimeException("Laporan penanganan bencana tidak ditemukan"));
    }

    @Transactional
    public LaporanPenangananBencana buatPenanganan(Integer idLaporanBencana, String emailPetugas,
                                                   LocalDate tanggal, String deskripsi,
                                                   Integer korbanLuka, Integer korbanMeninggal,
                                                   Integer korbanHilang, List<MultipartFile> fileFoto,
                                                   boolean langsungTutupLaporan) {
        LaporanBencana laporan = laporanBencanaRepository.findById(idLaporanBencana)
                .orElseThrow(() -> new RuntimeException("Laporan bencana tidak ditemukan"));

        if (laporan.getStatus_laporan() != StatusLaporan.terverifikasi) {
            throw new IllegalStateException("Penanganan hanya dapat dibuat untuk laporan yang sudah terverifikasi");
        }

        // Kunci aturan bisnis 0..1 per laporan bencana
        if (penangananRepository.findByIdLaporanBencana(idLaporanBencana).isPresent()) {
            throw new IllegalStateException("Laporan bencana ini sudah memiliki laporan penanganan");
        }

        Petugas petugas = ambilPetugasAktif(emailPetugas);
        validasiJumlahKorban(korbanLuka, korbanMeninggal, korbanHilang);

        LaporanPenangananBencana penanganan = LaporanPenangananBencana.builder()
                .laporanBencana(laporan)
                .petugas(petugas)
                .tanggal(tanggal != null ? tanggal : LocalDate.now())
                .deskripsi(deskripsi.trim())
                .korban_luka(korbanLuka != null ? korbanLuka : 0)
                .korban_meninggal(korbanMeninggal != null ? korbanMeninggal : 0)
                .korban_hilang(korbanHilang != null ? korbanHilang : 0)
                .build();

        List<String> paths = fileStorageService.simpanBanyakFoto(fileFoto, "penanganan");
        for (String path : paths) {
            penanganan.getFotoSet().add(Foto.builder().foto(path).build());
        }

        if (langsungTutupLaporan) {
            laporan.setStatus_laporan(StatusLaporan.ditutup);
            laporan.setPetugas(petugas);
            laporanBencanaRepository.save(laporan);
        }

        return penangananRepository.save(penanganan);
    }

    @Transactional
    public LaporanPenangananBencana editPenanganan(Integer idPenanganan, String emailPetugas,
                                                   LocalDate tanggal, String deskripsi,
                                                   Integer korbanLuka, Integer korbanMeninggal,
                                                   Integer korbanHilang, List<MultipartFile> fotoTambahan) {
        LaporanPenangananBencana penanganan = ambilDetailPenanganan(idPenanganan);
        Petugas petugas = ambilPetugasAktif(emailPetugas);
        validasiJumlahKorban(korbanLuka, korbanMeninggal, korbanHilang);

        if (tanggal != null) {
            penanganan.setTanggal(tanggal);
        }
        penanganan.setPetugas(petugas);
        penanganan.setDeskripsi(deskripsi.trim());
        penanganan.setKorban_luka(korbanLuka != null ? korbanLuka : 0);
        penanganan.setKorban_meninggal(korbanMeninggal != null ? korbanMeninggal : 0);
        penanganan.setKorban_hilang(korbanHilang != null ? korbanHilang : 0);

        List<String> paths = fileStorageService.simpanBanyakFoto(fotoTambahan, "penanganan");
        for (String path : paths) {
            penanganan.getFotoSet().add(Foto.builder().foto(path).build());
        }

        return penangananRepository.save(penanganan);
    }


    private void validasiJumlahKorban(Integer luka, Integer meninggal, Integer hilang) {
        if ((luka != null && luka < 0)
                || (meninggal != null && meninggal < 0)
                || (hilang != null && hilang < 0)) {
            throw new IllegalArgumentException("Jumlah korban tidak boleh bernilai negatif");
        }
    }
    private Petugas ambilPetugasAktif(String emailPetugas) {
        Petugas petugas = petugasRepository.findByEmail(emailPetugas)
                .orElseThrow(() -> new RuntimeException("Akun petugas tidak ditemukan"));

        if (petugas.getStatus_keaktifan() != StatusKeaktifan.aktif) {
            throw new RuntimeException("Akun petugas sedang dinonaktifkan");
        }
        return petugas;
    }
    @Transactional(readOnly = true)
    public Map<String, Long> ambilTotalKorbanHilangPerProvinsi() {
        List<Object[]> rows = penangananRepository.sumKorbanHilangTerverifikasiPerProvinsi();
        Map<String, Long> hasil = new HashMap<>();

        for (Object[] row : rows) {
            String idProvinsi = (String) row[0];
            Long totalHilang = ((Number) row[1]).longValue();
            hasil.put(idProvinsi, totalHilang);
        }
        return hasil;
    }
}