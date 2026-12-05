package com.simurban.simurban.controller;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

//untuk menampilkan data wilayah
@RestController
public class WilayahController {
    private final JdbcTemplate db;

    public WilayahController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping("/api/provinsi")
    public List<Map<String, Object>> provinsi() {
        return db.queryForList("SELECT id_provinsi AS id, nama FROM provinsi ORDER BY nama");
    }

    @GetMapping("/api/kabupaten")
    public List<Map<String, Object>> kabupaten(@RequestParam String provinsi) {
        return db.queryForList("SELECT id_kabupaten AS id, nama FROM kabupaten WHERE id_provinsi = ? ORDER BY nama", provinsi);
    }

    @GetMapping("/api/kecamatan")
    public List<Map<String, Object>> kecamatan(@RequestParam String kabupaten) {
        return db.queryForList("SELECT id_kecamatan AS id, nama FROM kecamatan WHERE id_kabupaten = ? ORDER BY nama", kabupaten);
    }

    @GetMapping("/api/desa")
    public List<Map<String, Object>> desa(@RequestParam String kecamatan) {
        return db.queryForList("SELECT id_desa AS id, nama FROM desa WHERE id_kecamatan = ? ORDER BY nama", kecamatan);
    }
}
