package com.simurban.simurban.repositories;

import java.util.List;
import java.util.Optional;

public interface wargaRepository {
    List<warga> findAllWarga();

    Optional<warga> findWargaBynik();

    Optional<warga> findWargaBynama();

    Optional<warga> findWargaByemail();

    Optional<warga> findWargaByno_telepon();

    Optional<warga> findWargaBystatus_keaktifan();
}
