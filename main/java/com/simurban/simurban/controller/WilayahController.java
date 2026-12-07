package com.simurban.simurban.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.simurban.simurban.services.WilayahService;

@RestController
public class WilayahController {
    private final WilayahService wilayahService;

    public WilayahController(WilayahService wilayahService) {
        this.wilayahService = wilayahService;
    }

    @GetMapping("/api/provinsi")
    public List<Map<String,Object>> provinsi() {
        return wilayahService.ambilSemuaProvinsi().stream()
                .map(p -> Map.<String, Object>of("id", p.getId_provinsi(), "nama", p.getNama()))
                .toList();
    }

    @GetMapping("/api/kabupaten")
    public List<Map<String,Object>> kabupaten(@RequestParam String provinsi) {
        return wilayahService.ambilKabupatenByProvinsi(provinsi).stream()
                .map(k -> Map.<String, Object>of("id", k.getId_kabupaten(), "nama", k.getNama()))
                .toList();
    }

    @GetMapping("/api/kecamatan")
    public List<Map<String,Object>> kecamatan(@RequestParam String kabupaten) {
        return wilayahService.ambilKecamatanByKabupaten(kabupaten).stream()
                .map(k -> Map.<String, Object>of("id", k.getId_kecamatan(), "nama", k.getNama()))
                .toList();
    }

    @GetMapping("/api/desa")
    public List<Map<String,Object>> desa(@RequestParam String kecamatan) {
        return wilayahService.ambilDesaByKecamatan(kecamatan).stream()
                .map(d -> Map.<String, Object>of("id", d.getId_desa(), "nama", d.getNama()))
                .toList();
    }
}