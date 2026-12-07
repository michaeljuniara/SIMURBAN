package com.simurban.simurban.services;

import com.simurban.simurban.models.wilayah.*;
import com.simurban.simurban.repositories.wilayah.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WilayahServiceTest {
    @Mock ProvinsiRepository provinsi; @Mock KabupatenRepository kabupaten;
    @Mock KecamatanRepository kecamatan; @Mock DesaRepository desa;
    @InjectMocks WilayahService service;

    @Test void simpanProvinsi_trimInputDanMemanggilSave() {
        when(provinsi.save(any(Provinsi.class))).thenAnswer(i->i.getArgument(0));
        Provinsi p=service.simpanProvinsi(" 32 "," Jawa Barat ");
        assertEquals("32",p.getId_provinsi()); assertEquals("Jawa Barat",p.getNama());
    }
    @Test void simpanKabupaten_provinsiTidakAdaGagal() {
        when(provinsi.findById("99")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,()->service.simpanKabupaten("990101","99","Kabupaten"));
        verify(kabupaten,never()).save(any());
    }
    @Test void simpanKabupaten_provinsiAdaBerhasil() {
        Provinsi p=Provinsi.builder().id_provinsi("32").nama("Jawa Barat").build();
        when(provinsi.findById("32")).thenReturn(Optional.of(p));
        when(kabupaten.save(any(Kabupaten.class))).thenAnswer(i->i.getArgument(0));
        Kabupaten k=service.simpanKabupaten("320101","32"," Kab A ");
        assertEquals("Kab A",k.getNama()); assertSame(p,k.getProvinsi());
    }
    @Test void hapusDesa_idTidakAdaGagal() {
        when(desa.existsById("3201010101001")).thenReturn(false);
        assertThrows(RuntimeException.class,()->service.hapusDesa("3201010101001"));
        verify(desa,never()).deleteById(anyString());
    }
    @Test void hapusDesa_idAdaMenghapus() {
        when(desa.existsById("3201010101001")).thenReturn(true);
        service.hapusDesa("3201010101001");
        verify(desa).deleteById("3201010101001");
    }
}
