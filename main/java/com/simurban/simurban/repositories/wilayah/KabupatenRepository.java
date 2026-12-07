// src/main/java/com/simurban/simurban/repositories/KabupatenRepository.java
package com.simurban.simurban.repositories.wilayah;

import com.simurban.simurban.models.wilayah.Kabupaten;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KabupatenRepository extends JpaRepository<Kabupaten, String> {

    @Query("SELECT k FROM Kabupaten k WHERE k.provinsi.id_provinsi = :idProvinsi ORDER BY k.nama ASC")
    List<Kabupaten> findByIdProvinsi(@Param("idProvinsi") String idProvinsi);
}