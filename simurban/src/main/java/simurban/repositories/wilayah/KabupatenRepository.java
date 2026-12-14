package simurban.repositories.wilayah;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.wilayah.Kabupaten;
import java.util.List;

public interface KabupatenRepository extends JpaRepository<Kabupaten, String> {
    List<Kabupaten> findByProvinsiIdProvinsiOrderByNamaAsc(String idProvinsi);
}