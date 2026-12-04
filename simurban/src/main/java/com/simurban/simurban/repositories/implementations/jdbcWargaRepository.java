package com.simurban.simurban.repositories.implementations;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.simurban.simurban.model.orang.Admin;
import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;

public class jdbcWargaRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public jdbcWargaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private Optional<Warga> findWargaById_warga(String id_warga) {
        String sql = "SELECT * FROM warga WHERE id_warga = ?";
        return jdbcTemplate.query(sql, new Object[] { id_warga }, (ResultSet rs) -> {
            if (rs.next()) {
                Warga warga = new Warga();
                warga.setNik(rs.getString("id_warga"));
                warga.setNama(rs.getString("nama"));
                warga.setEmail(rs.getString("email"));
                warga.setNo_telepon(rs.getString("no_telepon"));
                return Optional.of(warga);
            }
            return Optional.empty();
        });
    }

    public void tambahWarga(Warga warga) {
        String sql = "INSERT INTO warga (id_warga, nama, email, no_telepon) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, warga.getNik(), warga.getNama(), warga.getEmail(), warga.getNo_telepon());
    }

    public List<Warga> getAllWarga() {
        String sql = "SELECT * FROM warga";
        return jdbcTemplate.query(sql, (ResultSet rs) -> {
            List<Warga> wargaList = new ArrayList<>();
            while (rs.next()) {
                Warga warga = new Warga();
                warga.setNik(rs.getString("id_warga"));
                warga.setNama(rs.getString("nama"));
                warga.setEmail(rs.getString("email"));
                warga.setNo_telepon(rs.getString("no_telepon"));
                wargaList.add(warga);
            }
            return wargaList;
        });
    }

}