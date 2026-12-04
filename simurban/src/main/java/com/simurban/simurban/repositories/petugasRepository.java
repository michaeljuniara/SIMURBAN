package com.simurban.simurban.repositories;

import java.util.List;
import java.util.Optional;

import com.simurban.simurban.model.orang.Admin;
import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;

public interface petugasRepository {
    List<Petugas> findAllPetugas();

    Optional<Petugas> findPetugasByid_petugas();

    Optional<Petugas> findPetugasBynama();

    Optional<Petugas> findPetugasByemail();

    Optional<Petugas> findPetugasByno_telepon();

    Optional<Petugas> findPetugasBystatus_keaktifan();
}
