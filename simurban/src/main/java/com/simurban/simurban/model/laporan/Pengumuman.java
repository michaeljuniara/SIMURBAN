package com.simurban.simurban.model.laporan;

import com.simurban.simurban.model.enums.StatusPengumuman;
import com.simurban.simurban.model.orang.Admin;

import jakarta.persistence.*;

@Entity
@Table(name = "pengumuman")
public class Pengumuman {
    
    @Id 
    private Long id_pengumuman;

    @Column(length = 255, nullable = false)
    private String judul;

    private String deskripsi;

    @Enumerated (EnumType.STRING)
    private StatusPengumuman status_pengumuman;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin", nullable = false) // Otomatis merujuk ke @Id (id_admin) di Admin
    private Admin id_admin;

    public Long getId_pengumuman() {
        return id_pengumuman;
    }

    public void setId_pengumuman(Long id_pengumuman) {
        this.id_pengumuman = id_pengumuman;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public StatusPengumuman getStatus_pengumuman() {
        return status_pengumuman;
    }

    public void setStatus_pengumuman(StatusPengumuman status_pengumuman) {
        this.status_pengumuman = status_pengumuman;
    }

    public Admin getId_admin() {
        return id_admin;
    }

    public void setId_admin(Admin id_admin) {
        this.id_admin = id_admin;
    }
    
}
