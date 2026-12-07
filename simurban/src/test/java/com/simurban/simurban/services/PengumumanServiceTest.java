package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.StatusPengumuman;
import com.simurban.simurban.repositories.foto.FotoRepository;
import com.simurban.simurban.repositories.laporan.PengumumanRepository;
import com.simurban.simurban.repositories.orang.PetugasRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PengumumanServiceTest {
    @Mock PengumumanRepository pengumuman; @Mock FotoRepository foto;
    @Mock FileStorageService storage; @Mock PetugasRepository petugas;
    @InjectMocks PengumumanService service;

    @Test void ambilPengumumanAktif_memanggilRepositoryDenganStatusAktif() {
        when(pengumuman.findByStatusPengumuman(StatusPengumuman.aktif)).thenReturn(List.of());
        assertTrue(service.ambilPengumumanAktif().isEmpty());
        verify(pengumuman).findByStatusPengumuman(StatusPengumuman.aktif);
    }
    @Test void ambilDetailPengumuman_idTidakAdaMelemparException() {
        when(pengumuman.findById(404)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,()->service.ambilDetailPengumuman(404));
    }
}
