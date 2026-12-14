package simurban.repositories.orang;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.orang.Warga;
import java.util.Optional;

public interface WargaRepository extends JpaRepository<Warga, String> {
    Optional<Warga> findByEmail(String email);  
}