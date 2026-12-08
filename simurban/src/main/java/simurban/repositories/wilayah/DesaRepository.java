package simurban.repositories.wilayah;

import simurban.models.wilayah.Desa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DesaRepository extends JpaRepository<Desa, String> {

    @Query("""
            SELECT d
            FROM Desa d
            WHERE d.kecamatan.id_kecamatan = :idKecamatan
            ORDER BY d.nama ASC
            """)
    List<Desa> findByIdKecamatan(@Param("idKecamatan") String idKecamatan);
}