package simurban.repositories.laporan;

import simurban.models.laporan.LaporanPenangananBencana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LaporanPenangananBencanaRepository extends JpaRepository<LaporanPenangananBencana, Integer> {

    @Query("SELECT p FROM LaporanPenangananBencana p WHERE p.laporanBencana.idLaporanBencana = :idLaporan")
    Optional<LaporanPenangananBencana> findByIdLaporanBencana(@Param("idLaporan") Integer idLaporan);

    @Query("SELECT COUNT(p) > 0 FROM LaporanPenangananBencana p WHERE p.laporanBencana.idLaporanBencana = :idLaporan")
    boolean existsByIdLaporanBencana(@Param("idLaporan") Integer idLaporan);

    @Query("SELECT p FROM LaporanPenangananBencana p WHERE p.petugas.idPetugas = :idPetugas ORDER BY p.tanggal DESC")
    List<LaporanPenangananBencana> findByIdPetugas(@Param("idPetugas") Integer idPetugas);

    List<LaporanPenangananBencana> findAllByOrderByTanggalDesc();

    @Query(value = """
            SELECT k.idProvinsi, COALESCE(SUM(lpb.korban), 0)
            FROM laporanPenangananBencana lpb
            JOIN laporanBencana lb ON lb.idLaporanBencana = lpb.idLaporanBencana
            JOIN desa d ON d.idDesa = lb.idDesa
            JOIN kecamatan kec ON kec.idKecamatan = d.idKecamatan
            JOIN kabupaten k ON k.idKabupaten = kec.idKabupaten
            WHERE lb.statusLaporan = CAST('terverifikasi' AS status_laporan_enum)
            GROUP BY k.idProvinsi
            """, nativeQuery = true)
    List<Object[]> sumKorbanTerverifikasiPerProvinsi();
}