package com.simurban.simurban.repositories.laporan;

import com.simurban.simurban.models.laporan.LaporanPenangananBencana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LaporanPenangananBencanaRepository extends JpaRepository<LaporanPenangananBencana, Integer> {

    @Query("SELECT p FROM LaporanPenangananBencana p WHERE p.laporanBencana.id_laporan_bencana = :idLaporan")
    Optional<LaporanPenangananBencana> findByIdLaporanBencana(@Param("idLaporan") Integer idLaporan);

    @Query("SELECT COUNT(p) > 0 FROM LaporanPenangananBencana p WHERE p.laporanBencana.id_laporan_bencana = :idLaporan")
    boolean existsByIdLaporanBencana(@Param("idLaporan") Integer idLaporan);

    @Query("SELECT p FROM LaporanPenangananBencana p WHERE p.petugas.id_petugas = :idPetugas ORDER BY p.tanggal DESC")
    List<LaporanPenangananBencana> findByIdPetugas(@Param("idPetugas") Integer idPetugas);

    List<LaporanPenangananBencana> findAllByOrderByTanggalDesc();
}