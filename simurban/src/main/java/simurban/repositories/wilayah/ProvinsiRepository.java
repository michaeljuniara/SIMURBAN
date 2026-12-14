package simurban.repositories.wilayah;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.wilayah.Provinsi;
import java.util.List;

public interface ProvinsiRepository extends JpaRepository<Provinsi, String> {
    List<Provinsi> findAllByOrderByNamaAsc();
}