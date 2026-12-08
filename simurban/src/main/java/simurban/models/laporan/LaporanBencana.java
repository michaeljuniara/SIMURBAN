package simurban.models.laporan;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import simurban.models.enums.*;
import simurban.models.foto.Foto;
import simurban.models.orang.*;
import simurban.models.wilayah.Desa;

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

    @NotBlank
    @Size(max = 255)
    @Column(name = "judul", length = 255, nullable = false, columnDefinition = "VARCHAR(255)")
    private String judul;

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
    @Column(name = "tingkat_keparahan", nullable = false, columnDefinition = "tingkat_keparahan_enum")
    private TingkatKeparahanBencana tingkatKeparahan;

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
    @JoinColumn(name = "id_petugas") // Otomatis merujuk ke @Id (id_petugas) di Petugas
    private Petugas petugas;

    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(name = "foto_laporan_bencana", joinColumns = @JoinColumn(name = "id_laporan_bencana"), inverseJoinColumns = @JoinColumn(name = "id_foto"))
    @Builder.Default
    private Set<Foto> fotoSet = new HashSet<>();
}
