package simurban.models.laporan;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import simurban.models.foto.Foto;
import simurban.models.orang.Petugas;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_laporan_penanganan_bencana")
    private Integer idLaporanPenangananBencana;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_laporan_bencana", nullable = false, unique = true)
    private LaporanBencana laporanBencana;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas", nullable = false)
    private Petugas petugas;

    @NotNull
    @Column(name = "tanggal", nullable = false, columnDefinition = "DATE")
    @Builder.Default
    private LocalDate tanggal = LocalDate.now();

    @NotBlank
    @Column(name = "deskripsi", nullable = false, columnDefinition = "TEXT")
    private String deskripsi;

    @NotNull
    @Min(0)
    @Column(name = "korban_luka", nullable = false, columnDefinition = "INT")
    @Builder.Default
    private Integer korbanLuka = 0;

    @NotNull
    @Min(0)
    @Column(name = "korban_meninggal", nullable = false, columnDefinition = "INT")
    @Builder.Default
    private Integer korbanMeninggal = 0;

    @NotNull
    @Min(0)
    @Column(name = "korban_hilang", nullable = false)
    @Builder.Default
    private Integer korbanHilang = 0;

    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(name = "foto_penanganan_bencana", joinColumns = @JoinColumn(name = "id_laporan_penanganan_bencana"), inverseJoinColumns = @JoinColumn(name = "id_foto"))
    @Builder.Default
    private Set<Foto> fotoSet = new HashSet<>();
}
