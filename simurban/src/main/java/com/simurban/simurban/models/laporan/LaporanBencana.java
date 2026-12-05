package com.simurban.simurban.models.laporan;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.sql.Date;
import java.sql.Time;

import com.simurban.simurban.models.enums.*;
import com.simurban.simurban.models.orang.*;
import com.simurban.simurban.models.wilayah.Desa;

@Entity
@Table(name = "laporan_bencana")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LaporanBencana {
    @Id
    @Column(name = "id_laporan_bencana")
    private String id_laporan_bencana;

    @NotBlank 
    @Size(max = 255)
    @Column(name = "judul", length = 255, nullable = false)
    private String judul;

    @NotBlank 
    @Column(name = "tanggal", nullable = false)
    private Date tanggal;

    @NotBlank 
    @Column(name = "waktu", nullable = false)
    private Time waktu;

    @NotBlank 
    @Enumerated(EnumType.STRING)
    @Column(name = "tipe", nullable = false)
    private TipeBencana tipe;

    @NotBlank
    @Column(name = "deskripsi", nullable = false)
    private String deskripsi;

    @NotBlank
    @Enumerated(EnumType.STRING)
    @Column(name = "tingkat_keparahan")
    private TingkatKeparahanBencana tingkat_keparahan;

    @NotBlank
    @Enumerated(EnumType.STRING)
    @Column(name = "status_laporan")
    private StatusLaporan status_laporan;

    @Column(name = "catatan_penolakan")
    private String catatan_penolakan;

    @NotBlank
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nik", nullable = false) // Otomatis merujuk ke @Id (nik) di Warga
    private Warga nik;

    @NotBlank
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_desa", nullable = false) // Otomatis merujuk ke @Id (id_desa) di Desa
    private Desa id_desa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas") // Otomatis merujuk ke @Id (id_petugas) di Petugas
    private Petugas id_petugas;
}
