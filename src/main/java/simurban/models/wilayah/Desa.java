package simurban.models.wilayah;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "desa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Desa {
    @Id
    @NotBlank
    @Size (min = 13, max = 13)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_desa", length = 13, columnDefinition = "CHAR(13)")
    private String idDesa;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nama", length = 50, nullable = false, columnDefinition = "VARCHAR(50)")
    private String nama;

    @NotNull 
    @ManyToOne (optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kecamatan", nullable = false)
    private Kecamatan kecamatan;
}