package simurban.models.laporan;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import simurban.models.enums.StatusPengumuman;
import simurban.models.foto.Foto;
import simurban.models.orang.Petugas;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pengumuman")
    private Integer idPengumuman;

    @NotBlank
    @Size(max = 255)
    @Column(name = "judul", length = 255, nullable = false, columnDefinition = "VARCHAR(255)")
    private String judul;

    @NotNull
    @Column(name = "tanggal", nullable = false, columnDefinition = "DATE")
    @Builder.Default
    private LocalDate tanggal = LocalDate.now();

    @NotBlank
    @Column(name = "deskripsi", nullable = false, columnDefinition = "TEXT")
    private String deskripsi;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status_pengumuman", nullable = false, columnDefinition = "status_pengumuman_enum")
    @Builder.Default
    private StatusPengumuman statusPengumuman = StatusPengumuman.aktif;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas", nullable = false) // Otomatis merujuk ke @Id (id_petugas) di Petugas
    private Petugas petugas;

    @ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(name = "foto_pengumuman", joinColumns = @JoinColumn(name = "id_pengumuman"), inverseJoinColumns = @JoinColumn(name = "id_foto"))
    @Builder.Default
    private Set<Foto> fotoSet = new HashSet<>();
}
