package com.simurban.simurban.model.wilayah;

import jakarta.persistence.*;

@Entity
@Table(name = "provinsi")
public class Provinsi {
    @Id
    @Column(length = 2, nullable = false, unique = true)
    private String id_provinsi;

    @Column(length = 50, nullable = false)
    private String nama_provinsi;

    public String getId_provinsi() {
        return id_provinsi;
    }

    public String getNama_provinsi() {
        return nama_provinsi;
    }
}