package com.simurban.simurban.models.laporan;

import com.simurban.simurban.models.enums.StatusPengumuman;
import com.simurban.simurban.models.orang.Petugas;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "pengumuman")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pengumuman {
    
    @Id 
    @Column(name = "id_pengumuman")
    private Long id_pengumuman;

    @NotBlank 
    @Size(max = 255)
    @Column(name = "judul", length = 255, nullable = false)
    private String judul;

    @NotBlank
    @Column(name = "deskripsi",  nullable = false)
    private String deskripsi;

    @NotBlank 
    @Enumerated (EnumType.STRING)
    @Column(name = "status_pengumuman", nullable = false)
    private StatusPengumuman status_pengumuman;

    
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas", nullable = false) // Otomatis merujuk ke @Id (id_petugas) di Petugas
    private Petugas id_petugas;

}
