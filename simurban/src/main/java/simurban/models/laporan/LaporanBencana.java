package simurban.models.laporan;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import simurban.models.enums.StatusLaporan;
import simurban.models.enums.TipeBencana;
import simurban.models.foto.Foto;
import simurban.models.orang.Petugas;
import simurban.models.orang.Warga;
import simurban.models.wilayah.Desa;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idLaporanBencana;

    @NotNull
    @Column(name = "tanggal", nullable = false, columnDefinition = "DATE")
    @Builder.Default
    private LocalDate tanggal = LocalDate.now();

    @NotNull
    @Column(name = "waktu", nullable = false, columnDefinition = "TIME")
    @Builder.Default
    private LocalTime waktu = LocalTime.now();

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "tipe", nullable = false, columnDefinition = "tipe_bencana_enum")
    private TipeBencana tipe;

    @NotBlank
    @Column(name = "deskripsi", nullable = false, columnDefinition = "TEXT")
    private String deskripsi;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status_laporan", nullable = false, columnDefinition = "status_laporan_enum")
    @Builder.Default
    private StatusLaporan statusLaporan = StatusLaporan.dikirim;

    @Column(name = "catatan_penolakan", columnDefinition = "TEXT")
    private String catatanPenolakan;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "nik", nullable = false)
    private Warga warga;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_desa", nullable = false)
    private Desa desa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas")
    private Petugas petugas;

    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
            name = "foto_laporan_bencana",
            joinColumns = @JoinColumn(name = "id_laporan_bencana"),
            inverseJoinColumns = @JoinColumn(name = "id_foto")
    )
    @Builder.Default
    private Set<Foto> fotoSet = new HashSet<>();
}
