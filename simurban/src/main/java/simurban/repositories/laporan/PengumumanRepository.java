package simurban.repositories.laporan;

import org.springframework.data.jpa.repository.JpaRepository;
import simurban.models.enums.StatusPengumuman;
import simurban.models.laporan.Pengumuman;
import java.util.List;

public interface PengumumanRepository extends JpaRepository<Pengumuman, Integer> {
    List<Pengumuman> findByStatusPengumuman(StatusPengumuman statusPengumuman);
}