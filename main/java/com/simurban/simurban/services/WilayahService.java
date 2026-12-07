package com.simurban.simurban.services;

import com.simurban.simurban.models.wilayah.*;
import com.simurban.simurban.repositories.wilayah.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WilayahService {

    private final ProvinsiRepository provinsiRepository;
    private final KabupatenRepository kabupatenRepository;
    private final KecamatanRepository kecamatanRepository;
    private final DesaRepository desaRepository;


    @Transactional(readOnly = true)
    public List<Provinsi> ambilSemuaProvinsi() {
        return provinsiRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Kabupaten> ambilKabupatenByProvinsi(String idProvinsi) {
        return kabupatenRepository.findByIdProvinsi(idProvinsi);
    }

    @Transactional(readOnly = true)
    public List<Kecamatan> ambilKecamatanByKabupaten(String idKabupaten) {
        return kecamatanRepository.findByIdKabupaten(idKabupaten);
    }

    @Transactional(readOnly = true)
    public List<Desa> ambilDesaByKecamatan(String idKecamatan) {
        return desaRepository.findByIdKecamatan(idKecamatan);
    }

    @Transactional(readOnly = true)
    public List<Desa> ambilSemuaDesa() {
        return desaRepository.findAll();
    }


    @Transactional
    public Provinsi simpanProvinsi(String idProvinsi, String nama) {
        Provinsi provinsi = Provinsi.builder()
                .id_provinsi(idProvinsi.trim())
                .nama(nama.trim())
                .build();
        return provinsiRepository.save(provinsi);
    }

    @Transactional
    public Kabupaten simpanKabupaten(String idKabupaten, String idProvinsi, String nama) {
        Provinsi provinsi = provinsiRepository.findById(idProvinsi)
                .orElseThrow(() -> new RuntimeException("Provinsi tidak ditemukan"));

        Kabupaten kabupaten = Kabupaten.builder()
                .id_kabupaten(idKabupaten.trim())
                .provinsi(provinsi)
                .nama(nama.trim())
                .build();
        return kabupatenRepository.save(kabupaten);
    }

    @Transactional
    public Kecamatan simpanKecamatan(String idKecamatan, String idKabupaten, String nama) {
        Kabupaten kabupaten = kabupatenRepository.findById(idKabupaten)
                .orElseThrow(() -> new RuntimeException("Kabupaten tidak ditemukan"));

        Kecamatan kecamatan = Kecamatan.builder()
                .id_kecamatan(idKecamatan.trim())
                .kabupaten(kabupaten)
                .nama(nama.trim())
                .build();
        return kecamatanRepository.save(kecamatan);
    }

    @Transactional
    public Desa simpanDesa(String idDesa, String idKecamatan, String nama) {
        Kecamatan kecamatan = kecamatanRepository.findById(idKecamatan)
                .orElseThrow(() -> new RuntimeException("Kecamatan tidak ditemukan"));

        Desa desa = Desa.builder()
                .id_desa(idDesa.trim())
                .kecamatan(kecamatan)
                .nama(nama.trim())
                .build();
        return desaRepository.save(desa);
    }

    @Transactional
    public void hapusDesa(String idDesa) {
        if (!desaRepository.existsById(idDesa)) {
            throw new RuntimeException("Desa tidak ditemukan");
        }
        desaRepository.deleteById(idDesa);
    }
}