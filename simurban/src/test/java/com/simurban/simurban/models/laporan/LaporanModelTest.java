package com.simurban.simurban.models.laporan;

import com.simurban.simurban.models.enums.*;
import com.simurban.simurban.models.orang.Petugas;
import com.simurban.simurban.models.orang.Warga;
import com.simurban.simurban.models.wilayah.*;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class LaporanModelTest {
    private Validator validator;
    @BeforeEach void setUp() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }

    private Warga warga() { return Warga.builder().nik("3273010101010001").nama("Budi").email("budi@mail.com").password("secret").build(); }
    private Desa desa() {
        Provinsi p=Provinsi.builder().id_provinsi("32").nama("Jawa Barat").build();
        Kabupaten k=Kabupaten.builder().id_kabupaten("320101").nama("Kabupaten A").provinsi(p).build();
        Kecamatan kec=Kecamatan.builder().id_kecamatan("32010101").nama("Kecamatan A").kabupaten(k).build();
        return Desa.builder().id_desa("3201010101001").nama("Desa A").kecamatan(kec).build();
    }
    private Petugas petugas() { return Petugas.builder().nama("Petugas").email("petugas@mail.com").password("secret").status_keaktifan(StatusKeaktifan.aktif).build(); }

    @Test void laporanBencana_dataWajibTerisiValid() {
        LaporanBencana l = LaporanBencana.builder().judul("Banjir").tipe(TipeBencana.banjir)
            .deskripsi("Terjadi banjir").tingkat_keparahan(TingkatKeparahanBencana.sedang)
            .nik(warga()).id_desa(desa()).build();
        assertTrue(validator.validate(l).isEmpty());
    }
    @Test void laporanBencana_judulKosongInvalid() {
        LaporanBencana l = LaporanBencana.builder().judul(" ").tipe(TipeBencana.banjir)
            .deskripsi("Terjadi banjir").tingkat_keparahan(TingkatKeparahanBencana.sedang)
            .nik(warga()).id_desa(desa()).build();
        assertFalse(validator.validate(l).isEmpty());
    }
    @Test void laporanBencana_statusDefaultDikirim() {
        LaporanBencana l = LaporanBencana.builder().judul("Banjir").tipe(TipeBencana.banjir)
            .deskripsi("Terjadi banjir").tingkat_keparahan(TingkatKeparahanBencana.sedang)
            .nik(warga()).id_desa(desa()).build();
        assertEquals(StatusLaporan.dikirim, l.getStatus_laporan());
    }
    @Test void penanganan_jumlahKorbanTidakBolehNegatif() {
        LaporanPenangananBencana p = LaporanPenangananBencana.builder().laporanBencana(new LaporanBencana())
            .petugas(petugas()).deskripsi("Penanganan").korban_luka(-1).korban_meninggal(0).korban_hilang(0).build();
        assertFalse(validator.validate(p).isEmpty());
    }
    @Test void penanganan_jumlahKorbanNolValid() {
        LaporanPenangananBencana p = LaporanPenangananBencana.builder().laporanBencana(new LaporanBencana())
            .petugas(petugas()).deskripsi("Penanganan").korban_luka(0).korban_meninggal(0).korban_hilang(0).build();
        assertTrue(validator.validate(p).isEmpty());
    }
    @Test void pengumuman_judulKosongInvalid() {
        Pengumuman p = Pengumuman.builder().judul(" ").deskripsi("Info").petugas(petugas()).tanggal(LocalDate.now()).build();
        assertFalse(validator.validate(p).isEmpty());
    }
    @Test void pengumuman_statusDefaultAktif() {
        Pengumuman p = Pengumuman.builder().judul("Info").deskripsi("Informasi").petugas(petugas()).build();
        assertEquals(StatusPengumuman.aktif, p.getStatus_pengumuman());
    }
}
