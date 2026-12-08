package simurban.repositories.laporan;

import simurban.models.enums.StatusPengumuman;
import simurban.models.laporan.Pengumuman;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PengumumanRepository extends JpaRepository<Pengumuman, Integer> {

    @Query("""
            SELECT p
            FROM Pengumuman p
            WHERE p.status_pengumuman = :status
            ORDER BY p.tanggal DESC, p.id_pengumuman DESC
            """)
    List<Pengumuman> findByStatusPengumuman(@Param("status") StatusPengumuman status);

    @Query("""
            SELECT p
            FROM Pengumuman p
            WHERE p.petugas.id_petugas = :idPetugas
            ORDER BY p.tanggal DESC
            """)
    List<Pengumuman> findByIdPetugas(@Param("idPetugas") Integer idPetugas);

    List<Pengumuman> findAllByOrderByTanggalDesc();
}