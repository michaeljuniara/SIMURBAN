package com.simurban.simurban.repositories.implementations;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

//diatur oleh petugas, untuk menambahkan, mengupdate, dan menghapus laporan penanganan bencana
public class jdbcLaporanPenangananRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void addLaporanPenanganan(String id_laporan_bencana, String id_petugas, String deskripsi_penanganan,
            String status_penanganan) {
        String sqlTambahLaporanPenanganan = "INSERT INTO laporan_penanganan (id_laporan_bencana, id_petugas, deskripsi_penanganan, status_penanganan) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sqlTambahLaporanPenanganan, id_laporan_bencana, id_petugas, deskripsi_penanganan,
                status_penanganan);
    }

    public void updateLaporanPenanganan(String id_laporan_bencana, String id_petugas, String deskripsi_penanganan,
            String status_penanganan) {
        String sqlUpdateLaporanPenanganan = "UPDATE laporan_penanganan SET deskripsi_penanganan = ?, status_penanganan = ? WHERE id_laporan_bencana = ? AND id_petugas = ?";
        jdbcTemplate.update(sqlUpdateLaporanPenanganan, deskripsi_penanganan, status_penanganan, id_laporan_bencana,
                id_petugas);
    }

    public void deleteLaporanPenanganan(String id_laporan_bencana, String id_petugas) {
        String sqlDeleteLaporanPenanganan = "DELETE FROM laporan_penanganan WHERE id_laporan_bencana = ? AND id_petugas = ?";
        jdbcTemplate.update(sqlDeleteLaporanPenanganan, id_laporan_bencana, id_petugas);
    }
}
