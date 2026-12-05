package com.simurban.simurban.models.orang;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;


@Entity 
@Table (name = "admin")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_admin")
    private Integer id_admin;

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

    @Size(max = 15)
    @Pattern(regexp = "^08[0-9]{8,13}$", message = "Nomor telepon harus diawali 08 dan terdiri dari 10-15 digit")
    @Column(name = "no_telepon", length = 15, unique = true)
    private String no_telepon;
}
