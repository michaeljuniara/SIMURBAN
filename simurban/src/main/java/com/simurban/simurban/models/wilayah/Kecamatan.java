package com.simurban.simurban.models.wilayah;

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
    @Size (min = 8, max = 8)
    @Column(name = "id_kecamatan", length = 8)
    private String id_kecamatan;

    @NotBlank
    @Size(max = 50)
    @Column(name = "nama", length = 50, nullable = false)
    private String nama;

    @NotBlank 
    @ManyToOne
    @JoinColumn(name = "id_kabupaten", nullable = false)
    private Kabupaten kabupaten;
}
