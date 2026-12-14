package simurban.repositories.orang;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.orang.Petugas;
import java.util.Optional;

public interface PetugasRepository extends JpaRepository<Petugas, Integer> {
    Optional<Petugas> findByEmail(String email);
}