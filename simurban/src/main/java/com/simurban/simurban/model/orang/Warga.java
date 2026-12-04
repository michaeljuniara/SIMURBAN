package com.simurban.simurban.model.orang;

import jakarta.persistence.*;
import com.simurban.simurban.model.enums.StatusKeaktifan;
@Entity
@Table(name = "warga")
public class Warga {
    @Id 
    @Column(length = 16, nullable = false, unique = true)
    private String nik;

    @Column (length = 255, nullable = false)
    private String nama;

    @Column (length = 255, nullable = false, unique = true)
    private String email;

    @Column (length = 255, nullable = false)
    private String password;

    @Column (length = 15, nullable = false, unique = true)
    private String no_telepon;

    @Enumerated(EnumType.STRING)
    private StatusKeaktifan status_keaktifan;

    public String getNik() {
        return nik;
    }

    public void setNik(String nik) {
        this.nik = nik;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNo_telepon() {
        return no_telepon;
    }

    public void setNo_telepon(String no_telepon) {
        this.no_telepon = no_telepon;
    }

    public StatusKeaktifan getStatus_keaktifan() {
        return status_keaktifan;
    }

    public void setStatus_keaktifan(StatusKeaktifan status_keaktifan) {
        this.status_keaktifan = status_keaktifan;
    }
}
