package com.simurban.simurban.model.wilayah;

import jakarta.persistence.*;

@Entity
@Table(name = "desa")
public class Desa {
    @Id
    @Column(length = 13, nullable = false, unique = true)
    private String id_desa;

    @Column(length = 50, nullable = false)
    private String nama;

    @ManyToOne
    @JoinColumn(name = "id_kecamatan", nullable = false)
    private Kecamatan kecamatan;

    public String getId_desa() {
        return id_desa;
    }

    public String getNama() {
        return nama;
    }

    public Kecamatan getKecamatan() {
        return kecamatan;
    }    
}