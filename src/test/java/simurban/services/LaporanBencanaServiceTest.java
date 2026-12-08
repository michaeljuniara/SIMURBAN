package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import simurban.models.enums.*;
import simurban.models.foto.Foto;
import simurban.models.laporan.LaporanBencana;
import simurban.models.orang.Petugas;
import simurban.models.orang.Warga;
import simurban.models.wilayah.Desa;
import simurban.repositories.foto.FotoRepository;
import simurban.repositories.laporan.LaporanBencanaRepository;
import simurban.repositories.orang.PetugasRepository;
import simurban.repositories.orang.WargaRepository;
import simurban.repositories.wilayah.DesaRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests the report lifecycle: read, warga create/edit/delete, and petugas verification/rejection/closure. */
@ExtendWith(MockitoExtension.class)
class LaporanBencanaServiceTest {

    @Mock
    private LaporanBencanaRepository laporanRepository; // Mock for disaster-report retrieval and persistence.

    @Mock
    private WargaRepository wargaRepository; // Mock for finding the warga who submits or owns a report.

    @Mock
    private PetugasRepository petugasRepository; // Mock for validating the active petugas processing a report.

    @Mock
    private DesaRepository desaRepository; // Mock for resolving the village selected in a report.

    @Mock
    private FotoRepository fotoRepository; // Mock for deleting photo records linked to a deleted report.

    @Mock
    private FileStorageService fileStorageService; // Mock for physical photo storage and removal.

    @InjectMocks
    private LaporanBencanaService service; // Service under test with all dependencies replaced by mocks.

    private Warga warga(String email, StatusKeaktifan status) {
        // Build a warga object with the email and account status needed by each test scenario.
        return Warga.builder().nik("3273010101010001").nama("Budi").email(email)
                .password("password-plain").statusKeaktifan(status).build();
    }

    private Petugas petugas(String email, StatusKeaktifan status) {
        // Build a petugas object used to test active and inactive staff branches.
        return Petugas.builder().idPetugas(10).nama("Petugas A").email(email)
                .password("petugas-plain").statusKeaktifan(status).build();
    }

    private Desa desa() {
        // The service only needs the village ID in these unit tests, so the parent district is unnecessary.
        return Desa.builder().idDesa("3201010101001").nama("Desa A").build();
    }

    private LaporanBencana laporan(StatusLaporan status, Warga pemilik, Desa lokasi) {
        // Build a report with the status, owner, and village relevant to the test branch.
        return LaporanBencana.builder().idLaporanBencana(5).judul("Banjir")
                .tipe(TipeBencana.banjir).tingkatKeparahan(TingkatKeparahanBencana.sedang)
                .deskripsi("Air meluap").statusLaporan(status).warga(pemilik).desa(lokasi).build();
    }

    

    @Test
    void ambilDetailLaporan_idTersediaMengembalikanObjek() {
        // ARRANGE: Make report ID 5 available to the service.
        LaporanBencana expected = laporan(StatusLaporan.dikirim, warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(expected));

        // ACT: Request the report details.
        LaporanBencana result = service.ambilDetailLaporan(5);

        // ASSERT: The exact object returned by the repository is passed back.
        assertSame(expected, result);
    }

    @Test
    void ambilDetailLaporan_idTidakAdaMelemparException() {
        // ARRANGE: Simulate a report ID that does not exist.
        when(laporanRepository.findById(404)).thenReturn(Optional.empty());

        // ACT & ASSERT: A missing report must produce the service's not-found exception.
        assertThrows(RuntimeException.class, () -> service.ambilDetailLaporan(404));
    }

  

    @Test
    void buatLaporan_wargaAktifDanTidakAdaLaporanSerupaBerhasil() {
        // ARRANGE: Create an active warga, a village, and no existing reports that would block submission.
        Warga pemilik = warga("budi@mail.com", StatusKeaktifan.aktif);
        Desa lokasi = desa();
        when(wargaRepository.findByEmail("budi@mail.com")).thenReturn(Optional.of(pemilik));
        when(desaRepository.findById(lokasi.getIdDesa())).thenReturn(Optional.of(lokasi));
        when(laporanRepository.findAll()).thenReturn(List.of());
        when(fileStorageService.simpanBanyakFoto(List.of(), "bencana")).thenReturn(List.of());
        when(laporanRepository.save(any(LaporanBencana.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Submit a new flood report with no uploaded photographs.
        LaporanBencana result = service.buatLaporan("budi@mail.com", lokasi.getIdDesa(), " Banjir ",
                TipeBencana.banjir, TingkatKeparahanBencana.sedang, " Air meluap ", List.of());

        // ASSERT: Check normalized text, owner/location links, and the default submitted status.
        assertEquals("Banjir", result.getJudul());
        assertEquals("Air meluap", result.getDeskripsi());
        assertSame(pemilik, result.getWarga());
        assertSame(lokasi, result.getDesa());
        assertEquals(StatusLaporan.dikirim, result.getStatusLaporan());
        verify(laporanRepository).save(any(LaporanBencana.class));
    }

    @Test
    void buatLaporan_wargaNonaktifDitolak() {
        // ARRANGE: Resolve the email to a warga whose account has been deactivated.
        when(wargaRepository.findByEmail("budi@mail.com"))
                .thenReturn(Optional.of(warga("budi@mail.com", StatusKeaktifan.non_aktif)));

        // ACT & ASSERT: The service denies report creation before looking up the village or saving.
        assertThrows(AccessDeniedException.class, () -> service.buatLaporan("budi@mail.com", "3201010101001",
                "Banjir", TipeBencana.banjir, TingkatKeparahanBencana.sedang, "Info", List.of()));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
        verify(desaRepository, never()).findById(anyString());
    }

    @Test
    void buatLaporan_desaTidakDitemukanMelemparException() {
        // ARRANGE: The warga is active, but the selected village ID does not exist.
        when(wargaRepository.findByEmail("budi@mail.com"))
                .thenReturn(Optional.of(warga("budi@mail.com", StatusKeaktifan.aktif)));
        when(desaRepository.findById("3201010101001")).thenReturn(Optional.empty());

        // ACT & ASSERT: The report is not saved when its village cannot be found.
        assertThrows(RuntimeException.class, () -> service.buatLaporan("budi@mail.com", "3201010101001",
                "Banjir", TipeBencana.banjir, TingkatKeparahanBencana.sedang, "Info", List.of()));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void buatLaporan_laporanAktifDenganDesaDanTipeSamaDitolak() {
        // ARRANGE: An existing submitted report already covers the same village and disaster type.
        Warga pemilik = warga("budi@mail.com", StatusKeaktifan.aktif);
        Desa lokasi = desa();
        LaporanBencana existing = laporan(StatusLaporan.dikirim, pemilik, lokasi);
        when(wargaRepository.findByEmail("budi@mail.com")).thenReturn(Optional.of(pemilik));
        when(desaRepository.findById(lokasi.getIdDesa())).thenReturn(Optional.of(lokasi));
        when(laporanRepository.findAll()).thenReturn(List.of(existing));

        // ACT & ASSERT: The service prevents a duplicate active report for the same village/type pair.
        assertThrows(IllegalStateException.class, () -> service.buatLaporan("budi@mail.com", lokasi.getIdDesa(),
                "Banjir baru", TipeBencana.banjir, TingkatKeparahanBencana.berat, "Info lain", List.of()));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void buatLaporan_laporanTerdahuluDitolakTidakMenghalangiLaporanBaru() {
        // ARRANGE: A rejected report of the same type exists; rejected reports are not considered active duplicates.
        Warga pemilik = warga("budi@mail.com", StatusKeaktifan.aktif);
        Desa lokasi = desa();
        LaporanBencana rejected = laporan(StatusLaporan.ditolak, pemilik, lokasi);
        when(wargaRepository.findByEmail("budi@mail.com")).thenReturn(Optional.of(pemilik));
        when(desaRepository.findById(lokasi.getIdDesa())).thenReturn(Optional.of(lokasi));
        when(laporanRepository.findAll()).thenReturn(List.of(rejected));
        when(fileStorageService.simpanBanyakFoto(List.of(), "bencana")).thenReturn(List.of());
        when(laporanRepository.save(any(LaporanBencana.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Submit another report for the same village and disaster type.
        LaporanBencana result = service.buatLaporan("budi@mail.com", lokasi.getIdDesa(), "Banjir baru",
                TipeBencana.banjir, TingkatKeparahanBencana.sedang, "Info terbaru", List.of());

        // ASSERT: The new report is accepted and begins in the submitted state.
        assertEquals(StatusLaporan.dikirim, result.getStatusLaporan());
        verify(laporanRepository).save(any(LaporanBencana.class));
    }

    @Test
    void buatLaporan_laporanTerverifikasiDenganDesaDanTipeSamaJugaDitolak() {
        // ARRANGE: A verified report of the same disaster type already exists in the selected village.
        Warga pemilik = warga("budi@mail.com", StatusKeaktifan.aktif);
        Desa lokasi = desa();
        LaporanBencana existing = laporan(StatusLaporan.terverifikasi, pemilik, lokasi);
        when(wargaRepository.findByEmail("budi@mail.com")).thenReturn(Optional.of(pemilik));
        when(desaRepository.findById(lokasi.getIdDesa())).thenReturn(Optional.of(lokasi));
        when(laporanRepository.findAll()).thenReturn(List.of(existing));

        // ACT & ASSERT: A verified report is also considered active for duplicate prevention.
        assertThrows(IllegalStateException.class, () -> service.buatLaporan("budi@mail.com", lokasi.getIdDesa(),
                "Banjir baru", TipeBencana.banjir, TingkatKeparahanBencana.berat, "Info lain", List.of()));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void editLaporanWarga_pemilikDanStatusDikirimBerhasilMengubahData() {
        // ARRANGE: The report belongs to this warga and has not yet been processed.
        Warga pemilik = warga("budi@mail.com", StatusKeaktifan.aktif);
        Desa lokasiLama = desa();
        Desa lokasiBaru = Desa.builder().idDesa("3201010101002").nama("Desa B").build();
        LaporanBencana existing = laporan(StatusLaporan.dikirim, pemilik, lokasiLama);
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(desaRepository.findById(lokasiBaru.getIdDesa())).thenReturn(Optional.of(lokasiBaru));
        when(fileStorageService.simpanBanyakFoto(List.of(), "bencana")).thenReturn(List.of());
        when(laporanRepository.save(existing)).thenReturn(existing);

        // ACT: Edit the report's title, type, severity, description, and village.
        LaporanBencana result = service.editLaporanWarga(5, "budi@mail.com", lokasiBaru.getIdDesa(),
                " Longsor ", TipeBencana.kebakaran_hutan, TingkatKeparahanBencana.berat, " Perlu bantuan ", List.of());

        // ASSERT: Every editable value is updated and the report is saved.
        assertEquals("Longsor", result.getJudul());
        assertEquals(TipeBencana.kebakaran_hutan, result.getTipe());
        assertEquals(TingkatKeparahanBencana.berat, result.getTingkatKeparahan());
        assertEquals("Perlu bantuan", result.getDeskripsi());
        assertSame(lokasiBaru, result.getDesa());
        verify(laporanRepository).save(existing);
    }

    @Test
    void editLaporanWarga_bukanPemilikMelemparAccessDenied() {
        // ARRANGE: The report belongs to Budi, but another email attempts to edit it.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));

        // ACT & ASSERT: Ownership validation blocks the edit before the village lookup/save.
        assertThrows(AccessDeniedException.class, () -> service.editLaporanWarga(5, "oranglain@mail.com",
                "3201010101001", "Judul", TipeBencana.banjir, TingkatKeparahanBencana.ringan, "Info", List.of()));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void editLaporanWarga_statusSudahDiprosesMelemparIllegalState() {
        // ARRANGE: The report belongs to Budi but has already been verified by a petugas.
        LaporanBencana existing = laporan(StatusLaporan.terverifikasi,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));

        // ACT & ASSERT: The business rule prevents editing after report processing has started.
        assertThrows(IllegalStateException.class, () -> service.editLaporanWarga(5, "budi@mail.com",
                "3201010101001", "Judul", TipeBencana.banjir, TingkatKeparahanBencana.ringan, "Info", List.of()));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void hapusLaporanWarga_pemilikDanStatusDikirimMenghapusLaporanBesertaFoto() {
        // ARRANGE: Create an unprocessed report owned by Budi with one linked photo.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        Foto photo = Foto.builder().foto("/uploads/bencana/bukti.png").build();
        existing.setFotoSet(new HashSet<>(List.of(photo)));
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));

        // ACT: The owner deletes the report.
        service.hapusLaporanWarga(5, "budi@mail.com");

        // ASSERT: The physical photo, photo record, and report are all scheduled for deletion.
        verify(fileStorageService).hapusFileFisik("/uploads/bencana/bukti.png");
        verify(fotoRepository).deleteAll(List.of(photo));
        verify(laporanRepository).delete(existing);
    }

    @Test
    void hapusLaporanWarga_tanpaFotoTetapMenghapusLaporan() {
        // ARRANGE: The owner has an unprocessed report whose photo set is empty.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));

        // ACT: Delete the report even though there are no linked photos to clean up.
        service.hapusLaporanWarga(5, "budi@mail.com");

        // ASSERT: The report is deleted, while photo cleanup repositories are not called.
        verify(laporanRepository).delete(existing);
        verify(fileStorageService, never()).hapusFileFisik(anyString());
        verify(fotoRepository, never()).deleteAll(anyList());
    }

    @Test
    void hapusLaporanWarga_bukanPemilikTidakBolehMenghapus() {
        // ARRANGE: The report belongs to Budi while another warga attempts deletion.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));

        // ACT & ASSERT: The service denies deletion and does not call repository.delete().
        assertThrows(AccessDeniedException.class, () -> service.hapusLaporanWarga(5, "other@mail.com"));
        verify(laporanRepository, never()).delete(any(LaporanBencana.class));
    }

    @Test
    void hapusLaporanWarga_laporanSudahDiprosesTidakBolehDihapus() {
        // ARRANGE: The report belongs to Budi but its status is already verified.
        LaporanBencana existing = laporan(StatusLaporan.terverifikasi,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));

        // ACT & ASSERT: Processed reports cannot be deleted by a warga.
        assertThrows(IllegalStateException.class, () -> service.hapusLaporanWarga(5, "budi@mail.com"));
        verify(laporanRepository, never()).delete(any(LaporanBencana.class));
    }

    @Test
    void verifikasiLaporan_statusDikirimDanPetugasAktifMengubahStatus() {
        // ARRANGE: Provide a submitted report and an active petugas account.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        Petugas staff = petugas("petugas@mail.com", StatusKeaktifan.aktif);
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(laporanRepository.save(existing)).thenReturn(existing);

        // ACT: Verify the submitted report.
        LaporanBencana result = service.verifikasiLaporan(5, "petugas@mail.com");

        // ASSERT: Status becomes verified, rejection note is cleared, and the petugas is assigned.
        assertEquals(StatusLaporan.terverifikasi, result.getStatusLaporan());
        assertNull(result.getCatatanPenolakan());
        assertSame(staff, result.getPetugas());
        verify(laporanRepository).save(existing);
    }

    @Test
    void verifikasiLaporan_petugasNonaktifDitolak() {
        // ARRANGE: A report is submitted but the assigned petugas account is inactive.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com"))
                .thenReturn(Optional.of(petugas("petugas@mail.com", StatusKeaktifan.non_aktif)));

        // ACT & ASSERT: Inactive staff cannot verify reports and no save should occur.
        assertThrows(RuntimeException.class, () -> service.verifikasiLaporan(5, "petugas@mail.com"));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void verifikasiLaporan_statusBukanDikirimDitolak() {
        // ARRANGE: The report is already verified, so it is not eligible for another verification.
        LaporanBencana existing = laporan(StatusLaporan.terverifikasi,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com"))
                .thenReturn(Optional.of(petugas("petugas@mail.com", StatusKeaktifan.aktif)));

        // ACT & ASSERT: Only reports with the dikirim status can be verified.
        assertThrows(IllegalStateException.class, () -> service.verifikasiLaporan(5, "petugas@mail.com"));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }

    @Test
    void tolakLaporan_catatanKosongDitolakSebelumLookup() {
        // ACT & ASSERT: A rejection note is mandatory, so blank notes fail before database access.
        assertThrows(IllegalArgumentException.class, () -> service.tolakLaporan(5, "petugas@mail.com", "  "));
        verify(laporanRepository, never()).findById(5);
    }

    @Test
    void tolakLaporan_statusDikirimMenyimpanCatatanDanPetugas() {
        // ARRANGE: Set up a submitted report and an active petugas.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        Petugas staff = petugas("petugas@mail.com", StatusKeaktifan.aktif);
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(laporanRepository.save(existing)).thenReturn(existing);

        // ACT: Reject the report with a note that contains surrounding spaces.
        LaporanBencana result = service.tolakLaporan(5, "petugas@mail.com", "  Data tidak sesuai  ");

        // ASSERT: Status, trimmed rejection note, and processing petugas are stored.
        assertEquals(StatusLaporan.ditolak, result.getStatusLaporan());
        assertEquals("Data tidak sesuai", result.getCatatanPenolakan());
        assertSame(staff, result.getPetugas());
        verify(laporanRepository).save(existing);
    }

    @Test
    void tutupLaporan_statusTerverifikasiBerhasilDitutup() {
        // ARRANGE: Only a verified report can be closed by an active petugas.
        LaporanBencana existing = laporan(StatusLaporan.terverifikasi,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        Petugas staff = petugas("petugas@mail.com", StatusKeaktifan.aktif);
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(laporanRepository.save(existing)).thenReturn(existing);

        // ACT: Close the verified report.
        LaporanBencana result = service.tutupLaporan(5, "petugas@mail.com");

        // ASSERT: The status changes to ditutup and the processing petugas is attached.
        assertEquals(StatusLaporan.ditutup, result.getStatusLaporan());
        assertSame(staff, result.getPetugas());
        verify(laporanRepository).save(existing);
    }

    @Test
    void tutupLaporan_statusBelumTerverifikasiDitolak() {
        // ARRANGE: A submitted report has not reached the verified state.
        LaporanBencana existing = laporan(StatusLaporan.dikirim,
                warga("budi@mail.com", StatusKeaktifan.aktif), desa());
        when(laporanRepository.findById(5)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com"))
                .thenReturn(Optional.of(petugas("petugas@mail.com", StatusKeaktifan.aktif)));

        // ACT & ASSERT: A report cannot be closed before it has been verified.
        assertThrows(IllegalStateException.class, () -> service.tutupLaporan(5, "petugas@mail.com"));
        verify(laporanRepository, never()).save(any(LaporanBencana.class));
    }
}
