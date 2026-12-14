package simurban.repositories.wilayah;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.wilayah.Desa;
import java.util.List;

public interface DesaRepository extends JpaRepository<Desa, String> {
    List<Desa> findByKecamatanIdKecamatanOrderByNamaAsc(String idKecamatan);
}