package simurban.models.orang;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import simurban.models.enums.StatusKeaktifan;

@Entity
@Table(name = "petugas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Petugas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_petugas")
    private Integer idPetugas;

    @NotBlank
    @Size(max = 255)
    @Column(name = "nama", length = 255, nullable = false, columnDefinition = "VARCHAR(255)")
    private String nama;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(name = "email", length = 255, nullable = false, unique = true, columnDefinition = "VARCHAR(255)")
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(name = "password", length = 255, nullable = false, columnDefinition = "VARCHAR(255)")
    private String password;

    @Size(max = 15)
    @Pattern(regexp = "^08[0-9]{8,13}$", message = "Nomor telepon harus diawali 08 dan terdiri dari 10-15 digit")
    @Column(name = "no_telepon", length = 15, unique = true, columnDefinition = "VARCHAR(15)")
    private String noTelepon;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status_keaktifan", nullable = false, columnDefinition = "status_keaktifan_enum")
    @Builder.Default
    private StatusKeaktifan statusKeaktifan = StatusKeaktifan.aktif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_admin")
    private Admin updatedByAdmin;
}
