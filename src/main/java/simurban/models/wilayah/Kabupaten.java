package simurban.models.wilayah;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity 
@Table(name = "kabupaten")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Kabupaten {
    @Id
    @NotBlank   
    @Size (min = 6, max = 6)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_kabupaten", length = 6, columnDefinition = "CHAR(6)")
    private String idKabupaten;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nama", length = 50, nullable = false, columnDefinition = "VARCHAR(50)")
    private String nama;

    @NotNull    
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_provinsi", nullable = false)
    private Provinsi provinsi;
}
