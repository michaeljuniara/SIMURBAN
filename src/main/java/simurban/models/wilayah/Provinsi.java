package simurban.models.wilayah;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "provinsi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Provinsi {
    @Id
    @NotBlank
    @Size (min = 2, max = 2)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_provinsi", length = 2, columnDefinition = "CHAR(2)")
    private String idProvinsi;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nama", length = 50, nullable = false, columnDefinition = "VARCHAR(50)")
    private String nama;
}