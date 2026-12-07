package com.simurban.simurban.repositories.wilayah;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WilayahRepositoryContractTest {
    @Test void provinsi_repositoryMenyediakanUrutanNama() throws Exception {
        assertEquals(java.util.List.class, ProvinsiRepository.class.getMethod("findAllByOrderByNamaAsc").getReturnType());
    }
    @Test void kabupaten_repositoryFilterByProvinsi() throws Exception {
        assertEquals(java.util.List.class, KabupatenRepository.class.getMethod("findByIdProvinsi", String.class).getReturnType());
    }
    @Test void kecamatan_repositoryFilterByKabupaten() throws Exception {
        assertEquals(java.util.List.class, KecamatanRepository.class.getMethod("findByIdKabupaten", String.class).getReturnType());
    }
    @Test void desa_repositoryFilterByKecamatan() throws Exception {
        assertEquals(java.util.List.class, DesaRepository.class.getMethod("findByIdKecamatan", String.class).getReturnType());
    }
}
