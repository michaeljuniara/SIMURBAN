package simurban.repositories.wilayah;

import simurban.models.wilayah.Kecamatan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KecamatanRepository extends JpaRepository<Kecamatan, String> {

    @Query("""
            SELECT k
            FROM Kecamatan k
            WHERE k.kabupaten.id_kabupaten = :idKabupaten
            ORDER BY k.nama ASC
            """)
    List<Kecamatan> findByIdKabupaten(@Param("idKabupaten") String idKabupaten);
}