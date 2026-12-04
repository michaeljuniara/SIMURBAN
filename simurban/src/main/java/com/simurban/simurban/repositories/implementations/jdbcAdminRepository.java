package com.simurban.simurban.repositories.implementations;

import java.beans.Statement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.simurban.simurban.model.orang.Admin;
import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;

import jakarta.activation.DataSource;

public class jdbcAdminRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public jdbcAdminRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    //nama, email, password, no_telepon
    private Optional<Admin> findAdminById_admin(String id_admin) {
        String sql = "SELECT * FROM admin WHERE id_admin = " + id_admin;
        return jdbcTemplate.query(sql, new Object[] { id_admin }, (ResultSet rs) -> {
            if (rs.next()) {
                Admin admin = new Admin();
                admin.setId_admin(rs.getString("id_admin"));
                admin.setNama(rs.getString("nama"));
                admin.setEmail(rs.getString("email"));
                admin.setNo_telepon(rs.getString("no_telepon"));
                return Optional.of(admin);
            }
            return Optional.empty();
        });
    }

    public void banWarga(Warga warga) {
        String sql = "UPDATE warga set status_keaktifan='non_aktif' where id_warga= " + warga.getId_warga();
        jdbcTemplate.update(sql);
    }

    public void unbanWarga(Warga warga) {
        String sql = "UPDATE warga set status_keaktifan='aktif' where id_warga= " + warga.getId_warga();
        jdbcTemplate.update(sql);
    }

    public void banPetugas(Petugas petugas) {
        String sql = "UPDATE petugas set status_keaktifan='non_aktif' where id_petugas=?";
        jdbcTemplate.update(sql, petugas.getId_petugas());
    }

    public void unbanPetugas(Petugas petugas) {
        String sql = "UPDATE petugas set status_keaktifan='aktif' where id_petugas=?";
        jdbcTemplate.update(sql, petugas.getId_petugas());
    }
}
