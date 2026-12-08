package simurban.repositories.orang;

import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.Warga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WargaRepository extends JpaRepository<Warga, String> {

    Optional<Warga> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByNik(String nik);

    @Query("SELECT COUNT(w) > 0 FROM Warga w WHERE w.noTelepon = :noTelepon")
    boolean existsByNoTelepon(@Param("noTelepon") String noTelepon);

    List<Warga> findByStatusKeaktifan(@Param("status") StatusKeaktifan status);

    List<Warga> findAllByOrderByNamaAsc();
}