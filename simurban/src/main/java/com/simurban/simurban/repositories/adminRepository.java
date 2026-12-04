package com.simurban.simurban.repositories;

import java.util.List;
import java.util.Optional;

import com.simurban.simurban.model.orang.Admin;
import com.simurban.simurban.model.orang.Petugas;
import com.simurban.simurban.model.orang.Warga;

public interface adminRepository {
    List<Admin> findAllAdmin();

    Optional<Admin> findAdminByid_admin();

    Optional<Admin> findAdminBynama();

    Optional<Admin> findAdminByemail();

    Optional<Admin> findAdminByno_telepon();
}
