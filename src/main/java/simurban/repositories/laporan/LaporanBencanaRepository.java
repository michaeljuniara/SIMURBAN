package simurban.repositories.laporan;

import simurban.models.enums.StatusLaporan;
import simurban.models.enums.TipeBencana;
import simurban.models.laporan.LaporanBencana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LaporanBencanaRepository extends JpaRepository<LaporanBencana, Integer> {

    List<LaporanBencana> findAllByOrderByTanggalDescWaktuDesc();

    List<LaporanBencana> findByTipe(TipeBencana tipe);

    @Query("SELECT l FROM LaporanBencana l WHERE l.statusLaporan = :status ORDER BY l.tanggal DESC, l.waktu DESC")
    List<LaporanBencana> findByStatusLaporan(@Param("status") StatusLaporan status);

    @Query("SELECT l FROM LaporanBencana l WHERE l.warga.nik = :nik ORDER BY l.tanggal DESC, l.waktu DESC")
    List<LaporanBencana> findByNikWarga(@Param("nik") String nik);

    @Query("SELECT l FROM LaporanBencana l WHERE l.desa.idDesa = :idDesa ORDER BY l.tanggal DESC, l.waktu DESC")
    List<LaporanBencana> findByIdDesa(@Param("idDesa") String idDesa);

    @Query("SELECT l FROM LaporanBencana l WHERE l.desa.idDesa = :idDesa AND l.statusLaporan = :status ORDER BY l.tanggal DESC, l.waktu DESC")
    List<LaporanBencana> findByDesaAndStatus(@Param("idDesa") String idDesa, @Param("status") StatusLaporan status);

    @Query("SELECT COUNT(l) > 0 FROM LaporanBencana l WHERE l.desa.idDesa = :idDesa AND l.tipe = :tipe AND l.statusLaporan IN :statuses")
    boolean existsLaporanAktifDiDesaDanTipe(@Param("idDesa") String idDesa,
                                            @Param("tipe") TipeBencana tipe,
                                            @Param("statuses") List<StatusLaporan> statuses);
}