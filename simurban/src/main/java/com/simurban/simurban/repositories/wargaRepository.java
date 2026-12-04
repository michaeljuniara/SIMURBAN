package com.simurban.simurban.repositories;

import java.util.List;
import java.util.Optional;

import com.simurban.simurban.model.orang.Admin;
import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;

public interface wargaRepository {
    List<Warga> findAllWarga();

    Optional<Warga> findWargaBynik();

    Optional<Warga> findWargaBynama();

    Optional<Warga> findWargaByemail();

    Optional<Warga> findWargaByno_telepon();

    Optional<Warga> findWargaBystatus_keaktifan();
}
