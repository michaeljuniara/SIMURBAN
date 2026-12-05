package com.simurban.simurban.models.laporan;

import java.sql.Date;

import com.simurban.simurban.models.orang.Petugas;

import jakarta.validation.constraints.*;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "laporan_penanganan_bencana")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LaporanPenangananBencana {
    
    @Id 
    @Column(name = "id_laporan_bencana")
    private Long id_laporan_penanganan_bencana;

    @NotBlank
    @OneToOne 
    @JoinColumn(name = "id_laporan_bencana", nullable = false)
    private LaporanBencana laporanBencana;

    @NotBlank
    @ManyToOne
    @JoinColumn(name = "id_petugas", nullable = true)
    private Petugas petugas;

    @NotBlank 
    @Column(name = "tanggal", nullable = false)
    private Date tanggal;

    @NotBlank
    @Column(name = "deskripsi")
    private String deskripsi;

    @NotBlank
    @Column(name = "korban_luka")
    private Integer korban_luka;

    @NotBlank
    @Column(name = "korban_meninggal")
    private Integer korban_meninggal;

    @NotBlank
    @Column(name = "korban_hilang")
    private Integer korban_hilang;
}
