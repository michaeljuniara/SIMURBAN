package com.simurban.simurban.repositories.wilayah;

import com.simurban.simurban.models.wilayah.Provinsi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProvinsiRepository extends JpaRepository<Provinsi, String> {

    List<Provinsi> findAllByOrderByNamaAsc();
}