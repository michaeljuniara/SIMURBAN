package simurban.repositories.laporan;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.enums.StatusLaporan;
import simurban.models.enums.TipeBencana;
import simurban.models.laporan.LaporanBencana;
import java.util.List;

public interface LaporanBencanaRepository extends JpaRepository<LaporanBencana, Integer> {
    List<LaporanBencana> findByStatusLaporan(StatusLaporan statusLaporan);
    List<LaporanBencana> findByStatusLaporanIn(List<StatusLaporan> statusLaporan);
    List<LaporanBencana> findByWargaNik(String nik);
    boolean existsByDesaIdDesaAndTipeAndStatusLaporanIn(String idDesa, TipeBencana tipe, List<StatusLaporan> statusLaporan);
}