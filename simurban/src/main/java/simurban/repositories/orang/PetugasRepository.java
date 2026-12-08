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

    boolean existsByEmail(String email);

    @Query("""
            SELECT COUNT(p) > 0
            FROM Petugas p
            WHERE p.no_telepon = :noTelepon
            """)
    boolean existsByNoTelepon(@Param("noTelepon") String noTelepon);

    @Query("""
            SELECT p
            FROM Petugas p
            WHERE p.status_keaktifan = :status
            ORDER BY p.nama ASC
            """)
    List<Petugas> findByStatusKeaktifan(@Param("status") StatusKeaktifan status);

    List<Petugas> findAllByOrderByNamaAsc();
}