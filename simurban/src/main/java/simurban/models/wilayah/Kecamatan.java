package simurban.models.wilayah;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "kecamatan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kecamatan {
    @Id
    @NotBlank
    @Size (min = 8, max = 8)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_kecamatan", length = 8, columnDefinition = "CHAR(8)")
    private String idKecamatan;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nama", length = 50, nullable = false, columnDefinition = "VARCHAR(50)")
    private String nama;

    @NotNull
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kabupaten", nullable = false)
    private Kabupaten kabupaten;
}
