package com.simurban.simurban.repositories.implementations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class jdbcVerifikasiLaporan {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void verifikasiLaporan(String id_laporan_bencana, String status_laporan) {
        String sqlVerifikasiLaporan = "UPDATE laporan_bencana SET status_laporan ='diverifikasi' WHERE id_laporan_bencana = ?";
        jdbcTemplate.update(sqlVerifikasiLaporan, status_laporan, id_laporan_bencana);
    }

    public void tolakLaporan(String id_laporan_bencana, String status_laporan) {
        String sqlVerifikasiLaporan = "UPDATE laporan_bencana SET status_laporan = 'ditolak' WHERE id_laporan_bencana = ?";
        jdbcTemplate.update(sqlVerifikasiLaporan, status_laporan, id_laporan_bencana);
    }

    public void tutupLaporan(String id_laporan_bencana, String status_laporan) {
        String sqlVerifikasiLaporan = "UPDATE laporan_bencana SET status_laporan = 'ditutup' WHERE id_laporan_bencana = ?";
        jdbcTemplate.update(sqlVerifikasiLaporan, status_laporan, id_laporan_bencana);
    }
}
