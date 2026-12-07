package com.simurban.simurban.models.wilayah;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class WilayahModelTest {
    private Validator validator;
    @BeforeEach void setUp() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }

    @Test void provinsi_idDuaKarakterValid() {
        Provinsi p = Provinsi.builder().id_provinsi("32").nama("Jawa Barat").build();
        assertTrue(validator.validate(p).isEmpty());
    }
    @Test void provinsi_idKurangDariDuaKarakterInvalid() {
        Provinsi p = Provinsi.builder().id_provinsi("3").nama("Jawa Barat").build();
        assertFalse(validator.validate(p).isEmpty());
    }
    @Test void kabupaten_idEnamKarakterValidDenganProvinsi() {
        Provinsi p = Provinsi.builder().id_provinsi("32").nama("Jawa Barat").build();
        Kabupaten k = Kabupaten.builder().id_kabupaten("320101").nama("Kabupaten A").provinsi(p).build();
        assertTrue(validator.validate(k).isEmpty());
    }
    @Test void kabupaten_tanpaProvinsiInvalid() {
        Kabupaten k = Kabupaten.builder().id_kabupaten("320101").nama("Kabupaten A").build();
        assertFalse(validator.validate(k).isEmpty());
    }
    @Test void kecamatan_idDelapanKarakterValidDenganKabupaten() {
        Provinsi p = Provinsi.builder().id_provinsi("32").nama("Jawa Barat").build();
        Kabupaten k = Kabupaten.builder().id_kabupaten("320101").nama("Kabupaten A").provinsi(p).build();
        Kecamatan kec = Kecamatan.builder().id_kecamatan("32010101").nama("Kecamatan A").kabupaten(k).build();
        assertTrue(validator.validate(kec).isEmpty());
    }
    @Test void desa_idTigaBelasKarakterValidDenganKecamatan() {
        Provinsi p = Provinsi.builder().id_provinsi("32").nama("Jawa Barat").build();
        Kabupaten k = Kabupaten.builder().id_kabupaten("320101").nama("Kabupaten A").provinsi(p).build();
        Kecamatan kec = Kecamatan.builder().id_kecamatan("32010101").nama("Kecamatan A").kabupaten(k).build();
        Desa d = Desa.builder().id_desa("3201010101001").nama("Desa A").kecamatan(kec).build();
        assertTrue(validator.validate(d).isEmpty());
    }
}
