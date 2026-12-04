package com.simurban.simurban.model.laporan;

import java.sql.Date;

import com.simurban.simurban.model.orang.Petugas;

import jakarta.persistence.*;

@Entity
@Table(name = "laporan_penanganan_bencana")
public class LaporanPenangananBencana {
    
    @Id 
    private Long id_laporan_penanganan_bencana;

    @OneToOne 
    @JoinColumn(name = "id_laporan_bencana", nullable = false)
    private LaporanBencana laporanBencana;

    @ManyToOne
    @JoinColumn(name = "id_petugas", nullable = true)
    private Petugas petugas;

    private Date tanggal;

    private String deskripsi;

    private Integer korban_luka;

    private Integer korban_meninggal;

    private Integer korban_hilang;
}
