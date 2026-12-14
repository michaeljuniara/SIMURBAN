package simurban.repositories.wilayah;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.wilayah.Kecamatan;
import java.util.List;

public interface KecamatanRepository extends JpaRepository<Kecamatan, String> {
    List<Kecamatan> findByKabupatenIdKabupatenOrderByNamaAsc(String idKabupaten);
}