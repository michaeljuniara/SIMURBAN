package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import simurban.models.enums.StatusKeaktifan;
import simurban.models.enums.StatusLaporan;
import simurban.models.laporan.LaporanBencana;
import simurban.models.laporan.LaporanPenangananBencana;
import simurban.models.orang.Petugas;
import simurban.repositories.laporan.LaporanBencanaRepository;
import simurban.repositories.laporan.LaporanPenangananBencanaRepository;
import simurban.repositories.orang.PetugasRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests handling-report rules, including verified-report requirements and victim-count validation. */
@ExtendWith(MockitoExtension.class)
class LaporanPenangananBencanaServiceTest {

    @Mock
    private LaporanPenangananBencanaRepository penangananRepository; // Mock for handling-report reads and writes.

    @Mock
    private LaporanBencanaRepository laporanBencanaRepository; // Mock for the disaster report being handled.

    @Mock
    private PetugasRepository petugasRepository; // Mock for checking the active petugas.

    @Mock
    private FileStorageService fileStorageService; // Mock for storing photos attached to a handling report.

    @InjectMocks
    private LaporanPenangananBencanaService service; // Service under test with mocked collaborators.

    private LaporanBencana verifiedReport() {
        // Build a report in the only status accepted by buatPenanganan().
        return LaporanBencana.builder().idLaporanBencana(12).statusLaporan(StatusLaporan.terverifikasi).build();
    }

    private Petugas activePetugas() {
        // Build a petugas whose account is allowed to create or edit a handling report.
        return Petugas.builder().idPetugas(4).nama("Petugas").email("petugas@mail.com")
                .statusKeaktifan(StatusKeaktifan.aktif).build();
    }

    @Test
    void ambilPenangananByIdLaporan_meneruskanIdKeRepository() {
        // ARRANGE: Make the repository return an empty Optional for a report with no handling record.
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.empty());

        // ACT: Query the handling record by its related disaster-report ID.
        Optional<LaporanPenangananBencana> result = service.ambilPenangananByIdLaporan(12);

        // ASSERT: The Optional result is passed through unchanged and the proper query is used.
        assertTrue(result.isEmpty());
        verify(penangananRepository).findByIdLaporanBencana(12);
    }

    @Test
    void ambilDetailPenanganan_idAdaMengembalikanData() {
        // ARRANGE: Prepare a handling report with ID 9.
        LaporanPenangananBencana expected = LaporanPenangananBencana.builder()
                .idLaporanPenangananBencana(9).laporanBencana(verifiedReport())
                .petugas(activePetugas()).deskripsi("Evakuasi").build();
        when(penangananRepository.findById(9)).thenReturn(Optional.of(expected));

        // ACT: Retrieve the handling report by its own ID.
        LaporanPenangananBencana result = service.ambilDetailPenanganan(9);

        // ASSERT: The repository's object is returned.
        assertSame(expected, result);
    }

    @Test
    void ambilDetailPenanganan_idTidakAdaMelemparException() {
        // ARRANGE: Simulate a missing handling-report ID.
        when(penangananRepository.findById(404)).thenReturn(Optional.empty());

        // ACT & ASSERT: The service throws when no handling report exists.
        assertThrows(RuntimeException.class, () -> service.ambilDetailPenanganan(404));
    }

    @Test
    void buatPenanganan_laporanTerverifikasiPetugasAktifBerhasil() {
        // ARRANGE: Set up a verified report, active petugas, no existing handling record, and no photos.
        LaporanBencana report = verifiedReport();
        Petugas staff = activePetugas();
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(report));
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.empty());
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(fileStorageService.simpanBanyakFoto(List.of(), "penanganan")).thenReturn(List.of());
        when(penangananRepository.save(any(LaporanPenangananBencana.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Create a handling report with null date and victim counts to exercise default values.
        LaporanPenangananBencana result = service.buatPenanganan(
                12, "petugas@mail.com", null, " Evakuasi warga ", null, null, null, List.of(), false);

        // ASSERT: Date defaults to today, counters default to zero, and the trimmed description is saved.
        assertEquals(LocalDate.now(), result.getTanggal());
        assertEquals("Evakuasi warga", result.getDeskripsi());
        assertEquals(0, result.getKorbanLuka());
        assertEquals(0, result.getKorbanMeninggal());
        assertEquals(0, result.getKorbanHilang());
        assertSame(report, result.getLaporanBencana());
        assertSame(staff, result.getPetugas());
        verify(penangananRepository).save(any(LaporanPenangananBencana.class));
    }

    @Test
    void buatPenanganan_langsungTutupTrueMengubahStatusLaporanUtama() {
        // ARRANGE: A verified report has no handling record and is processed by an active petugas.
        LaporanBencana report = verifiedReport();
        Petugas staff = activePetugas();
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(report));
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.empty());
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(fileStorageService.simpanBanyakFoto(List.of(), "penanganan")).thenReturn(List.of());
        when(penangananRepository.save(any(LaporanPenangananBencana.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Create the handling record with the option to close the main report enabled.
        service.buatPenanganan(12, "petugas@mail.com", LocalDate.of(2026, 12, 8),
                "Penanganan selesai", 1, 0, 0, List.of(), true);

        // ASSERT: The main report transitions to ditutup and is saved separately.
        assertEquals(StatusLaporan.ditutup, report.getStatusLaporan());
        assertSame(staff, report.getPetugas());
        verify(laporanBencanaRepository).save(report);
    }

    @Test
    void buatPenanganan_laporanBelumTerverifikasiDitolak() {
        // ARRANGE: A submitted report is not eligible for a handling record.
        LaporanBencana report = LaporanBencana.builder().idLaporanBencana(12)
                .statusLaporan(StatusLaporan.dikirim).build();
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(report));

        // ACT & ASSERT: The status check rejects the request before duplicate or staff lookups.
        assertThrows(IllegalStateException.class, () -> service.buatPenanganan(
                12, "petugas@mail.com", LocalDate.now(), "Deskripsi", 0, 0, 0, List.of(), false));
        verify(penangananRepository, never()).save(any(LaporanPenangananBencana.class));
        verify(petugasRepository, never()).findByEmail(anyString());
    }

    @Test
    void buatPenanganan_laporanSudahMemilikiPenangananDitolak() {
        // ARRANGE: The main report is verified, but a handling report already exists for it.
        LaporanBencana report = verifiedReport();
        LaporanPenangananBencana existing = LaporanPenangananBencana.builder()
                .idLaporanPenangananBencana(20).laporanBencana(report)
                .petugas(activePetugas()).deskripsi("Existing").build();
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(report));
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.of(existing));

        // ACT & ASSERT: The one-handling-record-per-report rule blocks a duplicate.
        assertThrows(IllegalStateException.class, () -> service.buatPenanganan(
                12, "petugas@mail.com", LocalDate.now(), "Deskripsi", 0, 0, 0, List.of(), false));
        verify(penangananRepository, never()).save(any(LaporanPenangananBencana.class));
    }

    @Test
    void buatPenanganan_petugasTidakDitemukanDitolak() {
        // ARRANGE: The report is verified and has no handling record, but the staff email is unknown.
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(verifiedReport()));
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.empty());
        when(petugasRepository.findByEmail("unknown@mail.com")).thenReturn(Optional.empty());

        // ACT & ASSERT: A handling report cannot be created without an existing petugas account.
        assertThrows(RuntimeException.class, () -> service.buatPenanganan(
                12, "unknown@mail.com", LocalDate.now(), "Deskripsi", 0, 0, 0, List.of(), false));
        verify(penangananRepository, never()).save(any(LaporanPenangananBencana.class));
    }

    @Test
    void buatPenanganan_petugasNonaktifDitolak() {
        // ARRANGE: The petugas exists but its status is non_aktif.
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(verifiedReport()));
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.empty());
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(
                Petugas.builder().email("petugas@mail.com").statusKeaktifan(StatusKeaktifan.non_aktif).build()));

        // ACT & ASSERT: Inactive petugas accounts cannot create handling reports.
        assertThrows(RuntimeException.class, () -> service.buatPenanganan(
                12, "petugas@mail.com", LocalDate.now(), "Deskripsi", 0, 0, 0, List.of(), false));
        verify(penangananRepository, never()).save(any(LaporanPenangananBencana.class));
    }

    @Test
    void buatPenanganan_jumlahKorbanNegatifDitolak() {
        // ARRANGE: All preconditions pass so the negative victim-count validation is reached.
        when(laporanBencanaRepository.findById(12)).thenReturn(Optional.of(verifiedReport()));
        when(penangananRepository.findByIdLaporanBencana(12)).thenReturn(Optional.empty());
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(activePetugas()));

        // ACT & ASSERT: A negative number of injured people is invalid and must not be persisted.
        assertThrows(IllegalArgumentException.class, () -> service.buatPenanganan(
                12, "petugas@mail.com", LocalDate.now(), "Deskripsi", -1, 0, 0, List.of(), false));
        verify(penangananRepository, never()).save(any(LaporanPenangananBencana.class));
    }

    @Test
    void editPenanganan_dataValidMengubahTanggalDeskripsiDanJumlahKorban() {
        // ARRANGE: Prepare an existing handling record and an active petugas.
        LaporanPenangananBencana existing = LaporanPenangananBencana.builder()
                .idLaporanPenangananBencana(9).laporanBencana(verifiedReport())
                .petugas(activePetugas()).tanggal(LocalDate.of(2026, 12, 1)).deskripsi("Awal")
                .korbanLuka(0).korbanMeninggal(0).korbanHilang(0).build();
        Petugas newStaff = Petugas.builder().idPetugas(6).email("petugas2@mail.com")
                .statusKeaktifan(StatusKeaktifan.aktif).build();
        when(penangananRepository.findById(9)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas2@mail.com")).thenReturn(Optional.of(newStaff));
        when(fileStorageService.simpanBanyakFoto(List.of(), "penanganan")).thenReturn(List.of());
        when(penangananRepository.save(existing)).thenReturn(existing);

        // ACT: Edit the date, text, staff, and victim totals.
        LocalDate editedDate = LocalDate.of(2026, 12, 8);
        LaporanPenangananBencana result = service.editPenanganan(
                9, "petugas2@mail.com", editedDate, " Penanganan diperbarui ", 3, 1, 2, List.of());

        // ASSERT: The existing entity now contains all new values and has been saved.
        assertEquals(editedDate, result.getTanggal());
        assertEquals("Penanganan diperbarui", result.getDeskripsi());
        assertEquals(3, result.getKorbanLuka());
        assertEquals(1, result.getKorbanMeninggal());
        assertEquals(2, result.getKorbanHilang());
        assertSame(newStaff, result.getPetugas());
        verify(penangananRepository).save(existing);
    }

    @Test
    void editPenanganan_tanggalNullMempertahankanTanggalLama() {
        // ARRANGE: The existing report has a known date and the editing petugas is active.
        LocalDate originalDate = LocalDate.of(2026, 12, 1);
        LaporanPenangananBencana existing = LaporanPenangananBencana.builder()
                .idLaporanPenangananBencana(9).laporanBencana(verifiedReport())
                .petugas(activePetugas()).tanggal(originalDate).deskripsi("Awal").build();
        when(penangananRepository.findById(9)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(activePetugas()));
        when(fileStorageService.simpanBanyakFoto(List.of(), "penanganan")).thenReturn(List.of());
        when(penangananRepository.save(existing)).thenReturn(existing);

        // ACT: Edit the report without providing a replacement date.
        LaporanPenangananBencana result = service.editPenanganan(
                9, "petugas@mail.com", null, "Deskripsi baru", 0, 0, 0, List.of());

        // ASSERT: The conditional date assignment is skipped, preserving the original date.
        assertEquals(originalDate, result.getTanggal());
        verify(penangananRepository).save(existing);
    }

    @Test
    void editPenanganan_jumlahKorbanNegatifDitolak() {
        // ARRANGE: An existing handling report and active petugas are available.
        LaporanPenangananBencana existing = LaporanPenangananBencana.builder()
                .idLaporanPenangananBencana(9).laporanBencana(verifiedReport())
                .petugas(activePetugas()).deskripsi("Awal").build();
        when(penangananRepository.findById(9)).thenReturn(Optional.of(existing));
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(activePetugas()));

        // ACT & ASSERT: A negative missing-person count is rejected before save.
        assertThrows(IllegalArgumentException.class, () -> service.editPenanganan(
                9, "petugas@mail.com", null, "Deskripsi", 0, 0, -1, List.of()));
        verify(penangananRepository, never()).save(any(LaporanPenangananBencana.class));
    }

    @Test
    void ambilTotalKorbanHilangPerProvinsi_mengubahBarisQueryMenjadiMap() {
        // ARRANGE: Simulate one aggregation row containing a province ID and a numeric total.
        when(penangananRepository.sumKorbanTerverifikasiPerProvinsi())
                .thenReturn(List.<Object[]>of(new Object[]{"32", 7L}));

        // ACT: Convert the repository aggregation rows into the province-to-total map.
        Map<String, Long> result = service.ambilTotalKorbanPerProvinsi();

        // ASSERT: The numeric value is converted to Long and stored under its province ID.
        assertEquals(1, result.size());
        assertEquals(7L, result.get("32"));
    }

    @Test
    void ambilTotalKorbanHilangPerProvinsi_tidakAdaBarisMenghasilkanMapKosong() {
        // ARRANGE: The aggregation query returns no province rows.
        when(penangananRepository.sumKorbanTerverifikasiPerProvinsi()).thenReturn(List.of());

        // ACT: Ask the service to construct the map from an empty result.
        Map<String, Long> result = service.ambilTotalKorbanPerProvinsi();

        // ASSERT: No rows means the resulting map is empty.
        assertTrue(result.isEmpty());
    }
}
