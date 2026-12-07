package com.simurban.simurban.repositories.laporan;

import com.simurban.simurban.models.enums.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LaporanRepositoryContractTest {
    @Test void laporanBencana_queryFilterStatusDanTipe() throws Exception {
        assertEquals(java.util.List.class, LaporanBencanaRepository.class.getMethod("findByTipe", TipeBencana.class).getReturnType());
        assertEquals(java.util.List.class, LaporanBencanaRepository.class.getMethod("findByStatusLaporan", StatusLaporan.class).getReturnType());
        assertEquals(boolean.class, LaporanBencanaRepository.class.getMethod("existsLaporanAktifDiDesaDanTipe", String.class, TipeBencana.class, java.util.List.class).getReturnType());
    }
    @Test void laporanPenanganan_queryCariByLaporan() throws Exception {
        assertEquals(java.util.Optional.class, LaporanPenangananBencanaRepository.class.getMethod("findByIdLaporanBencana", Integer.class).getReturnType());
        assertEquals(boolean.class, LaporanPenangananBencanaRepository.class.getMethod("existsByIdLaporanBencana", Integer.class).getReturnType());
    }
    @Test void pengumuman_queryFilterStatus() throws Exception {
        assertEquals(java.util.List.class, PengumumanRepository.class.getMethod("findByStatusPengumuman", StatusPengumuman.class).getReturnType());
    }
}
