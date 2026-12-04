package com.simurban.simurban.repositories;

import java.util.List;
import java.util.Optional;

public interface adminRepository {
    List<admin> findAllAdmin();

    Optional<admin> findAdminByid_admin();

    Optional<admin> findAdminBynama();

    Optional<admin> findAdminByemail();

    Optional<admin> findAdminByno_telepon();
}
