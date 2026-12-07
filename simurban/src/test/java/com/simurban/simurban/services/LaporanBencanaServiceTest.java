package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.*;
import com.simurban.simurban.models.laporan.LaporanBencana;
import com.simurban.simurban.models.orang.*;
import com.simurban.simurban.repositories.laporan.LaporanBencanaRepository;
import com.simurban.simurban.repositories.orang.*;
import com.simurban.simurban.repositories.foto.FotoRepository;
import com.simurban.simurban.repositories.wilayah.DesaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LaporanBencanaServiceTest {
    @Mock LaporanBencanaRepository laporan; @Mock WargaRepository warga;
    @Mock PetugasRepository petugas; @Mock DesaRepository desa;
    @Mock FotoRepository foto; @Mock FileStorageService storage;
    @InjectMocks LaporanBencanaService service;

    @Test void ambilDetailLaporan_idAdaMengembalikanData() {
        LaporanBencana l=LaporanBencana.builder().judul("Banjir").build();
        when(laporan.findById(1)).thenReturn(Optional.of(l));
        assertSame(l,service.ambilDetailLaporan(1));
    }
    @Test void ambilDetailLaporan_idTidakAdaMelemparException() {
        when(laporan.findById(999)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,()->service.ambilDetailLaporan(999));
    }
    @Test void buatLaporan_wargaNonaktifDitolak() {
        Warga w=Warga.builder().nik("3273010101010001").nama("Budi").email("b@mail.com").password("pw")
            .status_keaktifan(StatusKeaktifan.non_aktif).build();
        when(warga.findByEmail("b@mail.com")).thenReturn(Optional.of(w));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
            ()->service.buatLaporan("b@mail.com","3201010101001","Banjir",TipeBencana.banjir,TingkatKeparahanBencana.sedang,"Info",List.of()));
        verify(laporan,never()).save(any());
    }
    @Test void tolakLaporan_catatanKosongDitolak() {
        assertThrows(IllegalArgumentException.class,()->service.tolakLaporan(1,"petugas@mail.com"," "));
        verify(laporan,never()).save(any());
    }
}
