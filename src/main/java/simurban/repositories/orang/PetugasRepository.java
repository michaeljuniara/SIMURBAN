package simurban.repositories.orang;

import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.Petugas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PetugasRepository extends JpaRepository<Petugas, Integer> {

    Optional<Petugas> findByEmail(String email);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Petugas p WHERE p.email = :email")
    boolean existsByEmail(@Param("email") String email);

    @Query("SELECT COUNT(p) > 0 FROM Petugas p WHERE p.noTelepon = :noTelepon")
    boolean existsByNoTelepon(@Param("noTelepon") String noTelepon);

    List<Petugas> findByStatusKeaktifan(@Param("status") StatusKeaktifan status);

    List<Petugas> findAllByOrderByNamaAsc();
}