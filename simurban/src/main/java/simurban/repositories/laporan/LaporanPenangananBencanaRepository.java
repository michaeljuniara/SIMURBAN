package simurban.repositories.laporan;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.laporan.LaporanPenangananBencana;
import java.util.Optional;

public interface LaporanPenangananBencanaRepository extends JpaRepository<LaporanPenangananBencana, Integer> {
    Optional<LaporanPenangananBencana> findByLaporanBencanaIdLaporanBencana(Integer idLaporanBencana);
}