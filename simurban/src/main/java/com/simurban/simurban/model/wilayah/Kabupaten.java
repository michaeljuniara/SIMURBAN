package com.simurban.simurban.model.wilayah;

import jakarta.persistence.*;

@Entity 
@Table(name = "kabupaten")
public class Kabupaten {
    @Id
    @Column(length = 6, nullable = false, unique = true)
    private String id_kabupaten;

    @Column(length = 50, nullable = false)
    private String nama;

    @ManyToOne
    @JoinColumn(name = "id_provinsi", nullable = false) // Foreign Key ke tabel provinsi
    private Provinsi provinsi;
    
    public String getId_kabupaten() {
        return id_kabupaten;
    }
    public String getNama() {
        return nama;
    }
    public Provinsi getProvinsi() {
        return provinsi;
    }
}
