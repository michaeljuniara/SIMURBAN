package simurban.repositories.foto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import simurban.models.foto.Foto;

@Repository
public interface FotoRepository extends JpaRepository<Foto, Integer> {
}
