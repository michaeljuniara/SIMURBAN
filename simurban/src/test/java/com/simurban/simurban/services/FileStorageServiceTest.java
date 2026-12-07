package com.simurban.simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {
    @TempDir Path temp;
    @Test void simpanSatuFoto_contentTypePngMenyimpanFile() throws Exception {
        FileStorageService service=new FileStorageService(temp.toString());
        MockMultipartFile file=new MockMultipartFile("file","bukti.png","image/png",new byte[]{1,2,3});
        String path=service.simpanSatuFoto(file,"bencana");
        assertTrue(path.startsWith("/uploads/bencana/"));
        assertEquals(1,Files.list(temp.resolve("bencana")).count());
    }
    @Test void simpanSatuFoto_contentTypeTidakDidukungDitolak() {
        FileStorageService service=new FileStorageService(temp.toString());
        MockMultipartFile file=new MockMultipartFile("file","cat.txt","text/plain",new byte[]{1});
        assertThrows(IllegalArgumentException.class,()->service.simpanSatuFoto(file,"bencana"));
    }
    @Test void simpanBanyakFoto_listKosongMenghasilkanListKosong() {
        FileStorageService service=new FileStorageService(temp.toString());
        assertTrue(service.simpanBanyakFoto(List.of(),"bencana").isEmpty());
    }
    @Test void hapusFileFisik_pathNullTidakMelemparException() {
        FileStorageService service=new FileStorageService(temp.toString());
        assertDoesNotThrow(()->service.hapusFileFisik(null));
    }
}
