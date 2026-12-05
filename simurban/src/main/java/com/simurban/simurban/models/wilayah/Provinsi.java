package com.simurban.simurban.models.wilayah;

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
    @Size (max = 2)
    @Column(name = "id_provinsi", length = 2)
    private String id_provinsi;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nama", length = 50, nullable = false)
    private String nama;
}