package com.simurban.simurban.model.wilayah;

import jakarta.persistence.*;

@Entity
@Table(name = "kecamatan")
public class Kecamatan {
    @Id
    @Column(length = 8, nullable = false, unique = true)
    private String id_kecamatan;

    @Column(length = 50, nullable = false)
    private String nama;

    @ManyToOne
    @JoinColumn(name = "id_kabupaten", nullable = false)
    private Kabupaten kabupaten;

    public String getId_kecamatan() {
        return id_kecamatan;
    }

    public String getNama() {
        return nama;
    }

    public Kabupaten getKabupaten() {
        return kabupaten;
    }
}
