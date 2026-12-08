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
    @Query("""
            SELECT p
            FROM LaporanPenangananBencana p
            WHERE p.laporanBencana.id_laporan_bencana = :idLaporan
            """)
    Optional<LaporanPenangananBencana> findByIdLaporanBencana(@Param("idLaporan") Integer idLaporan);

    @Query("""
            SELECT COUNT(p) > 0
            FROM LaporanPenangananBencana p
            WHERE p.laporanBencana.id_laporan_bencana = :idLaporan
            """)
    boolean existsByIdLaporanBencana(@Param("idLaporan") Integer idLaporan);

    @Query("""
            SELECT p
            FROM LaporanPenangananBencana p
            WHERE p.petugas.id_petugas = :idPetugas
            ORDER BY p.tanggal DESC
            """)
    List<LaporanPenangananBencana> findByIdPetugas(@Param("idPetugas") Integer idPetugas);

    List<LaporanPenangananBencana> findAllByOrderByTanggalDesc();

    @Query(value = """
            SELECT k.id_provinsi, COALESCE(SUM(lpb.korban_hilang), 0)
            FROM laporan_penanganan_bencana lpb
            JOIN laporan_bencana lb ON lb.id_laporan_bencana = lpb.id_laporan_bencana
            JOIN desa d ON d.id_desa = lb.id_desa
            JOIN kecamatan kec ON kec.id_kecamatan = d.id_kecamatan
            JOIN kabupaten k ON k.id_kabupaten = kec.id_kabupaten
            WHERE lb.status_laporan = CAST('terverifikasi' AS status_laporan_enum)
            GROUP BY k.id_provinsi
            """, nativeQuery = true)
    List<Object[]> sumKorbanHilangTerverifikasiPerProvinsi();
}