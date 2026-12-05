package com.simurban.simurban.models.orang;

import com.simurban.simurban.models.enums.StatusKeaktifan;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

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
    private String id_petugas;

    @NotBlank
    @Size(max = 255)
    @Column(name = "nama", length = 255, nullable = false)
    private String nama;

    @NotBlank
    @Size(max = 255)
    @Column(name = "email", length = 255, nullable = false, unique = true)
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(name = "password", length = 255, nullable = false)
    private String password;    

    @NotBlank
    @Size(max = 15)
    @Column(name = "no_telepon", length = 15, nullable = false, unique = true)
    private String no_telepon;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_keaktifan", nullable = false)
    private StatusKeaktifan status_keaktifan;
}
