package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import simurban.models.enums.StatusKeaktifan;
import simurban.models.enums.StatusPengumuman;
import simurban.models.foto.Foto;
import simurban.models.laporan.Pengumuman;
import simurban.models.orang.Petugas;
import simurban.repositories.foto.FotoRepository;
import simurban.repositories.laporan.PengumumanRepository;
import simurban.repositories.orang.PetugasRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests announcement retrieval and the create/edit/status/delete workflows performed by petugas. */
@ExtendWith(MockitoExtension.class)
class PengumumanServiceTest {

    @Mock
    private PengumumanRepository pengumumanRepository; // Mock for announcement queries and persistence.

    @Mock
    private FotoRepository fotoRepository; // Mock for photo records associated with announcements.

    @Mock
    private FileStorageService fileStorageService; // Mock for saving and deleting physical announcement photos.

    @Mock
    private PetugasRepository petugasRepository; // Mock for verifying that the authoring petugas is active.

    @InjectMocks
    private PengumumanService service; // Service under test with all collaborators injected as mocks.

    private Petugas activePetugas() {
        // Build an active staff account required by announcement write operations.
        return Petugas.builder().idPetugas(3).nama("Petugas").email("petugas@mail.com")
                .statusKeaktifan(StatusKeaktifan.aktif).build();
    }

    @Test
    void ambilPengumumanAktif_hanyaMemintaStatusAktif() {
        // ARRANGE: Configure the repository response for active announcements.
        List<Pengumuman> announcements = List.of();
        when(pengumumanRepository.findByStatusPengumuman(StatusPengumuman.aktif)).thenReturn(announcements);

        // ACT: Retrieve announcements that guests and other users may view as active.
        List<Pengumuman> result = service.ambilPengumumanAktif();

        // ASSERT: The service delegates using the active status filter.
        assertSame(announcements, result);
        verify(pengumumanRepository).findByStatusPengumuman(StatusPengumuman.aktif);
    }

    @Test
    void ambilSemuaPengumuman_mengembalikanSemuaData() {
        // ARRANGE: Provide an announcement list from the repository.
        List<Pengumuman> announcements = List.of(Pengumuman.builder().judul("Info").build());
        when(pengumumanRepository.findAll()).thenReturn(announcements);

        // ACT: Retrieve the complete announcement list.
        List<Pengumuman> result = service.ambilSemuaPengumuman();

        // ASSERT: The service returns the repository response unchanged.
        assertSame(announcements, result);
        verify(pengumumanRepository).findAll();
    }

    @Test
    void ambilDetailPengumuman_idAdaMengembalikanObjek() {
        // ARRANGE: Make an announcement with ID 8 available.
        Pengumuman expected = Pengumuman.builder().idPengumuman(8).judul("Peringatan").build();
        when(pengumumanRepository.findById(8)).thenReturn(Optional.of(expected));

        // ACT: Request the announcement details.
        Pengumuman result = service.ambilDetailPengumuman(8);

        // ASSERT: The exact announcement entity is returned.
        assertSame(expected, result);
    }

    @Test
    void ambilDetailPengumuman_idTidakAdaMelemparException() {
        // ARRANGE: Simulate an unknown announcement ID.
        when(pengumumanRepository.findById(404)).thenReturn(Optional.empty());

        // ACT & ASSERT: The service must report the missing announcement.
        assertThrows(RuntimeException.class, () -> service.ambilDetailPengumuman(404));
    }

    @Test
    void buatPengumuman_petugasAktifMenyimpanPengumumanAktif() {
        // ARRANGE: Resolve an active authoring petugas and make file storage return no photo paths.
        Petugas staff = activePetugas();
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(fileStorageService.simpanBanyakFoto(List.of(), "pengumuman")).thenReturn(List.of());
        when(pengumumanRepository.save(any(Pengumuman.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Create an announcement with leading/trailing whitespace around its text.
        Pengumuman result = service.buatPengumuman("petugas@mail.com", " Peringatan ", " Hujan deras ", List.of());

        // ASSERT: Text is trimmed, status defaults to active, and the author is attached.
        assertEquals("Peringatan", result.getJudul());
        assertEquals("Hujan deras", result.getDeskripsi());
        assertEquals(StatusPengumuman.aktif, result.getStatusPengumuman());
        assertSame(staff, result.getPetugas());
        assertNotNull(result.getTanggal());
        verify(pengumumanRepository).save(any(Pengumuman.class));
    }

    @Test
    void buatPengumuman_petugasNonaktifTidakBolehMembuatPengumuman() {
        // ARRANGE: Find the petugas, but return a non-active account.
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(
                Petugas.builder().email("petugas@mail.com").statusKeaktifan(StatusKeaktifan.non_aktif).build()));

        // ACT & ASSERT: An inactive staff account is rejected before photos are stored or data is saved.
        assertThrows(RuntimeException.class,
                () -> service.buatPengumuman("petugas@mail.com", "Judul", "Isi", List.of()));
        verify(pengumumanRepository, never()).save(any(Pengumuman.class));
        verify(fileStorageService, never()).simpanBanyakFoto(anyList(), anyString());
    }

    @Test
    void editPengumuman_statusNullMempertahankanStatusLama() {
        // ARRANGE: The announcement is archived; a null new status should leave it archived.
        Petugas staff = activePetugas();
        Pengumuman existing = Pengumuman.builder().idPengumuman(8).judul("Lama").deskripsi("Isi lama")
                .statusPengumuman(StatusPengumuman.arsip).petugas(staff).build();
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(pengumumanRepository.findById(8)).thenReturn(Optional.of(existing));
        when(fileStorageService.simpanBanyakFoto(List.of(), "pengumuman")).thenReturn(List.of());
        when(pengumumanRepository.save(existing)).thenReturn(existing);

        // ACT: Edit the title and body but intentionally do not provide a new status.
        Pengumuman result = service.editPengumuman(8, "petugas@mail.com", " Baru ", " Isi baru ", null, List.of());

        // ASSERT: Text and author are updated while the archived status is preserved.
        assertEquals("Baru", result.getJudul());
        assertEquals("Isi baru", result.getDeskripsi());
        assertEquals(StatusPengumuman.arsip, result.getStatusPengumuman());
        assertSame(staff, result.getPetugas());
        verify(pengumumanRepository).save(existing);
    }

    @Test
    void editPengumuman_statusNonNullMenggantiStatusLama() {
        // ARRANGE: The existing announcement is active and the authoring petugas is active.
        Petugas staff = activePetugas();
        Pengumuman existing = Pengumuman.builder().idPengumuman(8).judul("Info").deskripsi("Isi")
                .statusPengumuman(StatusPengumuman.aktif).petugas(staff).build();
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(pengumumanRepository.findById(8)).thenReturn(Optional.of(existing));
        when(fileStorageService.simpanBanyakFoto(List.of(), "pengumuman")).thenReturn(List.of());
        when(pengumumanRepository.save(existing)).thenReturn(existing);

        // ACT: Edit the announcement while explicitly requesting the archived status.
        Pengumuman result = service.editPengumuman(8, "petugas@mail.com", "Judul", "Isi",
                StatusPengumuman.arsip, List.of());

        // ASSERT: The non-null status value replaces the original status.
        assertEquals(StatusPengumuman.arsip, result.getStatusPengumuman());
        verify(pengumumanRepository).save(existing);
    }

    @Test
    void ubahStatusPengumuman_petugasAktifMengubahStatus() {
        // ARRANGE: Prepare an existing announcement and an active petugas who changes its status.
        Petugas staff = activePetugas();
        Pengumuman existing = Pengumuman.builder().idPengumuman(8).judul("Info")
                .statusPengumuman(StatusPengumuman.aktif).petugas(staff).build();
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(pengumumanRepository.findById(8)).thenReturn(Optional.of(existing));
        when(pengumumanRepository.save(existing)).thenReturn(existing);

        // ACT: Archive the announcement.
        Pengumuman result = service.ubahStatusPengumuman(8, "petugas@mail.com", StatusPengumuman.arsip);

        // ASSERT: The new status is applied and the updated announcement is saved.
        assertEquals(StatusPengumuman.arsip, result.getStatusPengumuman());
        verify(pengumumanRepository).save(existing);
    }

    @Test
    void hapusPengumuman_menghapusFotoFisikFotoRecordDanPengumuman() {
        // ARRANGE: Give the announcement one photo and ensure the petugas is active.
        Petugas staff = activePetugas();
        Foto photo = Foto.builder().foto("/uploads/pengumuman/info.png").build();
        Pengumuman existing = Pengumuman.builder().idPengumuman(8).judul("Info").petugas(staff)
                .fotoSet(new HashSet<>(List.of(photo))).build();
        when(petugasRepository.findByEmail("petugas@mail.com")).thenReturn(Optional.of(staff));
        when(pengumumanRepository.findById(8)).thenReturn(Optional.of(existing));

        // ACT: Delete the announcement as its active petugas.
        service.hapusPengumuman(8, "petugas@mail.com");

        // ASSERT: The file, associated photo row, and announcement row are all removed.
        verify(fileStorageService).hapusFileFisik("/uploads/pengumuman/info.png");
        verify(fotoRepository).deleteAll(List.of(photo));
        verify(pengumumanRepository).delete(existing);
        assertTrue(existing.getFotoSet().isEmpty());
    }
}
