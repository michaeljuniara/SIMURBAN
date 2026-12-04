package com.simurban.simurban.repositories.implementations;

import java.sql.Date;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

//ini buat petugas
public class jdbcPengumuman {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    
    public void addPengumuman(String judul, Date tanggal, String deskripsi, String status_pengumuman,
            String id_petugas) {
        String sqlTambahPengumuman = "INSERT INTO pengumuman (judul, tanggal, deskripsi, status_pengumuman, id_petugas) VALUES (?, ?, ?, ?, ?)                                                                                                                                                                                                                                                      66                                                                                                                                   ";
        jdbcTemplate.update(sqlTambahPengumuman, judul, LocalDate.now(), deskripsi, status_pengumuman, id_petugas);

    }

    public void deletePengumuman(String judul, Date tanggal, String deskripsi, String status_pengumuman,
            String id_petugas) {
        String sqlDeletePengumuman = "DELETE FROM pengumuman WHERE id_petugas = ?";
        jdbcTemplate.update(sqlDeletePengumuman, id_petugas);
    }
}
