package com.simurban.simurban.repositories.implementations;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class jdbcPetugasRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public jdbcPetugasRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private Optional<petugas> findPetugasById_petugas(String id_petugas) {
        String sql = "SELECT * FROM petugas WHERE id_petugas = ?";
        return jdbcTemplate.query(sql, new Object[] { id_petugas }, (ResultSet rs) -> {
            if (rs.next()) {
                petugas petugas = new petugas();
                petugas.setId_petugas(rs.getString("id_petugas"));
                petugas.setNama(rs.getString("nama"));
                petugas.setEmail(rs.getString("email"));
                petugas.setNo_telepon(rs.getString("no_telepon"));
                return Optional.of(petugas);
            }
            return Optional.empty();
        });
    }

    public List<petugas> getAllPetugas() {
        String sql = "SELECT * FROM petugas";
        return jdbcTemplate.query(sql, (ResultSet rs) -> {
            List<petugas> petugasList = new ArrayList<>();
            while (rs.next()) {
                petugas petugas = new petugas();
                petugas.setId_petugas(rs.getString("id_petugas"));
                petugas.setNama(rs.getString("nama"));
                petugas.setEmail(rs.getString("email"));
                petugas.setNo_telepon(rs.getString("no_telepon"));
                petugasList.add(petugas);
            }
            return petugasList;
        });
    }
}