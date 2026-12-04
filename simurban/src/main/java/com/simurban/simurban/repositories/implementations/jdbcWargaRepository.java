package com.simurban.simurban.repositories.implementations;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class jdbcWargaRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public jdbcWargaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private Optional<warga> findWargaById_warga(String id_warga) {
        String sql = "SELECT * FROM warga WHERE id_warga = ?";
        return jdbcTemplate.query(sql, new Object[] { id_warga }, (ResultSet rs) -> {
            if (rs.next()) {
                warga warga = new warga();
                warga.setId_warga(rs.getString("id_warga"));
                warga.setNama(rs.getString("nama"));
                warga.setEmail(rs.getString("email"));
                warga.setNo_telepon(rs.getString("no_telepon"));
                return Optional.of(warga);
            }
            return Optional.empty();
        });
    }

    public void tambahWarga(warga warga) {
        String sql = "INSERT INTO warga (id_warga, nama, email, no_telepon) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, warga.getId_warga(), warga.getNama(), warga.getEmail(), warga.getNo_telepon());
    }

    public List<warga> getAllWarga() {
        String sql = "SELECT * FROM warga";
        return jdbcTemplate.query(sql, (ResultSet rs) -> {
            List<warga> wargaList = new ArrayList<>();
            while (rs.next()) {
                warga warga = new warga();
                warga.setId_warga(rs.getString("id_warga"));
                warga.setNama(rs.getString("nama"));
                warga.setEmail(rs.getString("email"));
                warga.setNo_telepon(rs.getString("no_telepon"));
                wargaList.add(warga);
            }
            return wargaList;
        });
    }

}