package com.simurban.simurban.repositories.implementations;

import java.beans.Statement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.activation.DataSource;

//YANG WILAYAH GAPERLU ADA METHOD UNTUK MENGUBAH SI WILAYAH TERSEBUT paket getter aja

//diatur oleh warga, untuk menambahkan laporan bencana
public class jdbcTambahBencanaRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void addLaporanBencana(String judul, Date tanggal, Time waktu, Enum tipe, String deskripsi,
            Enum tingkat_keparahan,
            Enum status_laporan, String catatan_penolakan, String nik, String id_desa, String id_petugas) {
        String sqlTambahBencana = "INSERT INTO laporan_bencana (judul, tanggal, waktu, tipe, deskripsi, tingkat_keparahan, status_laporan, catatan_penolakan, nik, id_desa, id_petugas) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?";
        jdbcTemplate.update(sqlTambahBencana, judul, LocalDate.now(), LocalTime.now(), tipe, deskripsi,
                tingkat_keparahan, status_laporan, catatan_penolakan, nik, id_desa, id_petugas);
    }

    public void editLaporanBencana(String judul, Date tanggal, Time waktu, Enum tipe, String deskripsi,
            Enum tingkat_keparahan,
            Enum status_laporan, String catatan_penolakan, String nik, String id_desa, String id_petugas) {
        if (status_laporan.equals("DIKIRIM")) {
            String sqlTambahBencana = "UPDATE laporan_bencana SET (judul, tanggal, waktu, tipe, deskripsi, tingkat_keparahan, status_laporan, catatan_penolakan, nik, id_desa, id_petugas) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?";
            jdbcTemplate.update(sqlTambahBencana, judul, LocalDate.now(), LocalTime.now(), tipe, deskripsi,
                    tingkat_keparahan, status_laporan, catatan_penolakan, nik, id_desa, id_petugas);
        }
    }

}
