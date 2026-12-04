package com.simurban.simurban.repositories;

import java.util.List;
import java.util.Optional;

public interface petugasRepository {
    List<petugas> findAllPetugas();

    Optional<petugas> findPetugasByid_petugas();

    Optional<petugas> findPetugasBynama();

    Optional<petugas> findPetugasByemail();

    Optional<petugas> findPetugasByno_telepon();

    Optional<petugas> findPetugasBystatus_keaktifan();
}
