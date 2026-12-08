package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    @TempDir
    Path temporaryDirectory; 

    @Test
    void simpanBanyakFoto_daftarKosongMenghasilkanDaftarKosong() {
        FileStorageService service = new FileStorageService(temporaryDirectory.toString());
        List<String> paths = service.simpanBanyakFoto(List.of(), "bencana");
        assertTrue(paths.isEmpty());
    }

    @Test
    void simpanBanyakFoto_nullListMenghasilkanDaftarKosong() {
        FileStorageService service = new FileStorageService(temporaryDirectory.toString());
        List<String> paths = service.simpanBanyakFoto(null, "bencana");
        assertTrue(paths.isEmpty());
    }

    @Test
    void simpanBanyakFoto_mengabaikanElemenNullDanFileKosong() throws IOException {
        FileStorageService service = new FileStorageService(temporaryDirectory.toString());
        MockMultipartFile emptyFile = new MockMultipartFile("files", "empty.png", "image/png", new byte[0]);
        MockMultipartFile validFile = new MockMultipartFile("files", "valid.png", "image/png", new byte[]{4, 5});
        List<String> paths = service.simpanBanyakFoto(Arrays.asList(null, emptyFile, validFile), "bencana");
        assertEquals(1, paths.size());
        try (var filesInFolder = Files.list(temporaryDirectory.resolve("bencana"))) {
            assertEquals(1, filesInFolder.count());
        }
    }

    @Test
    void hapusFileFisik_pathYangValidMenghapusFile() throws Exception {
        FileStorageService service = new FileStorageService(temporaryDirectory.toString());
        MockMultipartFile file = new MockMultipartFile("file", "bukti.webp", "image/webp", new byte[]{9, 8, 7});
        String returnedPath = service.simpanSatuFoto(file, "bencana");
        String generatedName = returnedPath.substring(returnedPath.lastIndexOf('/') + 1);
        Path storedFile = temporaryDirectory.resolve("bencana").resolve(generatedName);
        assertTrue(Files.exists(storedFile));
        service.hapusFileFisik(returnedPath);
        assertFalse(Files.exists(storedFile));
    }

    @Test
    void hapusFileFisik_pathNullAtauKosongTidakMelemparException() {
        FileStorageService service = new FileStorageService(temporaryDirectory.toString());
        assertDoesNotThrow(() -> service.hapusFileFisik(null));
        assertDoesNotThrow(() -> service.hapusFileFisik("   "));
    }

    @Test
    void hapusFileFisik_pathKeluarDariRootTidakMenghapusFileDiLuarRoot() throws Exception {
        FileStorageService service = new FileStorageService(temporaryDirectory.toString());
        String outsideFileName = "outside-simurban-test-" + java.util.UUID.randomUUID() + ".txt";
        Path outsideFile = temporaryDirectory.getParent().resolve(outsideFileName);
        Files.writeString(outsideFile, "keep");

        try {
            service.hapusFileFisik("/uploads/../" + outsideFileName);
            assertTrue(Files.exists(outsideFile));
        } finally {
            Files.deleteIfExists(outsideFile);
        }
    }
}
