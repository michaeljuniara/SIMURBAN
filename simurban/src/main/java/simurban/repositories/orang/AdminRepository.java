package simurban.repositories.orang;

import simurban.models.orang.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Integer> {

    Optional<Admin> findByEmail(String email);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Admin a WHERE a.email = :email")
    boolean existsByEmail(@Param("email") String email);

    @Query("SELECT COUNT(a) > 0 FROM Admin a WHERE a.noTelepon = :noTelepon")
    boolean existsByNoTelepon(@Param("noTelepon") String noTelepon);
}