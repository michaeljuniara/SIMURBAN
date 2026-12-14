package simurban;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import simurban.models.enums.*;
import simurban.models.laporan.*;
import simurban.models.orang.*;
import simurban.models.wilayah.*;
import simurban.repositories.laporan.*;
import simurban.repositories.orang.*;
import simurban.repositories.wilayah.*;
import simurban.services.AdminService;
import simurban.services.AuthService;
import simurban.services.LaporanService;
import simurban.services.PengumumanService;
import simurban.services.WilayahService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WhiteBoxTest {

    // --- Repositories & Services ---
    @Mock private AdminRepository adminRepo;
    @Mock private PetugasRepository petugasRepo;
    @Mock private WargaRepository wargaRepo;
    @InjectMocks private AuthService authService;
    @InjectMocks private AdminService adminService;

    @Mock private LaporanBencanaRepository laporanRepo;
    @Mock private LaporanPenangananBencanaRepository penangananRepo;
    @Mock private DesaRepository desaRepo;
    @InjectMocks private LaporanService laporanService;

    @Mock private PengumumanRepository pengumumanRepo;
    @InjectMocks private PengumumanService pengumumanService;

    @Mock private ProvinsiRepository provinsiRepo;
    @Mock private KabupatenRepository kabupatenRepo;
    @Mock private KecamatanRepository kecamatanRepo;
    @InjectMocks private WilayahService wilayahService;

    private static final String TEST_SUFFIX = "_wb_test.jpg";

    @AfterEach
    void bersihkanFileUploadTest() throws IOException {
        for (String folder : List.of("uploads/laporan", "uploads/penanganan", "uploads/pengumuman")) {
            Path dir = Paths.get(folder);
            if (Files.exists(dir)) {
                try (Stream<Path> stream = Files.list(dir)) {
                    stream.filter(p -> p.getFileName().toString().endsWith(TEST_SUFFIX))
                          .forEach(p -> {
                              try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                          });
                }
            }
        }
    }

    private MultipartFile buatMockFoto(String nama, boolean kosong) throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        lenient().when(file.isEmpty()).thenReturn(kosong);
        lenient().when(file.getOriginalFilename()).thenReturn(nama);
        lenient().when(file.getInputStream()).thenReturn(new ByteArrayInputStream("img-bytes".getBytes()));
        return file;
    }

    // 1. WHITE-BOX TEST: AuthService
    @Nested
    @DisplayName("Modul AuthService")
    class AuthServiceWhiteBoxTest {

        @Test
        @DisplayName("WB-AUTH-01: Login Admin berhasil (Path 1)")
        void testLoginAdminBerhasil() {
            Admin admin = Admin.builder().idAdmin(1).email("admin@simurban.id").password("admin123").build();
            when(adminRepo.findByEmail("admin@simurban.id")).thenReturn(Optional.of(admin));

            AuthService.LoginInfo hasil = authService.login("  admin@simurban.id  ", "admin123");

            assertEquals("ADMIN", hasil.role());
            assertEquals("admin@simurban.id", hasil.email());
        }

        @Test
        @DisplayName("WB-AUTH-02: Login Petugas aktif berhasil (Path 2a)")
        void testLoginPetugasAktifBerhasil() {
            Petugas petugas = Petugas.builder()
                    .idPetugas(10).email("petugas@simurban.id").password("pass")
                    .statusKeaktifan(StatusKeaktifan.aktif).build();
            when(adminRepo.findByEmail("petugas@simurban.id")).thenReturn(Optional.empty());
            when(petugasRepo.findByEmail("petugas@simurban.id")).thenReturn(Optional.of(petugas));

            AuthService.LoginInfo hasil = authService.login("petugas@simurban.id", "pass");

            assertEquals("PETUGAS", hasil.role());
        }

        @Test
        @DisplayName("WB-AUTH-03: Login Petugas non-aktif ditolak (Path 2b)")
        void testLoginPetugasNonAktifDitolak() {
            Petugas petugas = Petugas.builder()
                    .email("petugas@simurban.id").password("pass")
                    .statusKeaktifan(StatusKeaktifan.non_aktif).build();
            when(adminRepo.findByEmail("petugas@simurban.id")).thenReturn(Optional.empty());
            when(petugasRepo.findByEmail("petugas@simurban.id")).thenReturn(Optional.of(petugas));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> authService.login("petugas@simurban.id", "pass"));
            assertEquals("Akun petugas non-aktif.", ex.getMessage());
        }

    }

    // 2. WHITE-BOX TEST: AdminService
    @Nested
    @DisplayName("Modul AdminService")
    class AdminServiceWhiteBoxTest {

        @Test
        @DisplayName("WB-ADM-01: toggleWarga membalik status aktif <-> non_aktif")
        void testToggleWargaDuaCabang() {
            Admin admin = Admin.builder().email("admin@id").build();
            Warga warga = Warga.builder().nik("3201").statusKeaktifan(StatusKeaktifan.aktif).build();

            when(wargaRepo.findById("3201")).thenReturn(Optional.of(warga));
            when(adminRepo.findByEmail("admin@id")).thenReturn(Optional.of(admin));

            // Cabang 1: aktif -> non_aktif
            adminService.toggleWarga("3201", "admin@id");
            assertEquals(StatusKeaktifan.non_aktif, warga.getStatusKeaktifan());

            // Cabang 2: non_aktif -> aktif
            adminService.toggleWarga("3201", "admin@id");
            assertEquals(StatusKeaktifan.aktif, warga.getStatusKeaktifan());
            verify(wargaRepo, times(2)).save(warga);
        }

        @Test
        @DisplayName("WB-ADM-02: togglePetugas membalik status aktif <-> non_aktif")
        void testTogglePetugasDuaCabang() {
            Petugas petugas = Petugas.builder().idPetugas(5).statusKeaktifan(StatusKeaktifan.non_aktif).build();
            when(petugasRepo.findById(5)).thenReturn(Optional.of(petugas));
            when(adminRepo.findByEmail("admin@id")).thenReturn(Optional.empty());

            adminService.togglePetugas(5, "admin@id");
            assertEquals(StatusKeaktifan.aktif, petugas.getStatusKeaktifan());

            adminService.togglePetugas(5, "admin@id");
            assertEquals(StatusKeaktifan.non_aktif, petugas.getStatusKeaktifan());
            verify(petugasRepo, times(2)).save(petugas);
        }
    }

    // 3. WHITE-BOX TEST: LaporanService
    @Nested
    @DisplayName("Modul LaporanService")
    class LaporanServiceWhiteBoxTest {

        @Test
        @DisplayName("WB-LAP-01: kirimLaporan menolak laporan duplikat pada desa & tipe yang sama")
        void testKirimLaporanDuplikatDitolak() {
            when(laporanRepo.existsByDesaIdDesaAndTipeAndStatusLaporanIn(
                    eq("320101"), eq(TipeBencana.banjir), anyList())).thenReturn(true);

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> laporanService.kirimLaporan("w@id", "320101", TipeBencana.banjir,
                            LocalDate.now(), LocalTime.now(), "Banjir", null));

            assertTrue(ex.getMessage().contains("masih aktif"));
            verify(laporanRepo, never()).save(any());
        }
    }

    // 4. WHITE-BOX TEST: PengumumanService & WilayahService
    @Nested
    @DisplayName("Modul PengumumanService & WilayahService")
    class PengumumanDanWilayahWhiteBoxTest {

        @Test
        @DisplayName("WB-PNG-01: buat pengumuman & toggleStatus aktif <-> arsip")
        void testBuatDanTogglePengumuman() throws IOException {
            Petugas petugas = Petugas.builder().idPetugas(1).email("ptg@id").build();
            when(petugasRepo.findByEmail("ptg@id")).thenReturn(Optional.of(petugas));

            MultipartFile foto = buatMockFoto("info" + TEST_SUFFIX, false);
            pengumumanService.buat("  Siaga Banjir  ", "  Harap waspada  ", "ptg@id", new MultipartFile[]{ foto });

            ArgumentCaptor<Pengumuman> captor = ArgumentCaptor.forClass(Pengumuman.class);
            verify(pengumumanRepo).save(captor.capture());
            Pengumuman tersimpan = captor.getValue();
            assertEquals(StatusPengumuman.aktif, tersimpan.getStatusPengumuman());
            assertEquals(1, tersimpan.getFotoSet().size());

            // Uji toggleStatus dua arah
            when(pengumumanRepo.findById(1)).thenReturn(Optional.of(tersimpan));
            pengumumanService.toggleStatus(1);
            assertEquals(StatusPengumuman.arsip, tersimpan.getStatusPengumuman());

            pengumumanService.toggleStatus(1);
            assertEquals(StatusPengumuman.aktif, tersimpan.getStatusPengumuman());
        }
    }
}