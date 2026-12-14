package simurban.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.Petugas;
import simurban.models.orang.Warga;
import simurban.repositories.orang.AdminRepository;
import simurban.repositories.orang.PetugasRepository;
import simurban.repositories.orang.WargaRepository;

import java.util.List;

@Service
public class AdminService {

        @Autowired
        private AdminRepository adminRepo;
        @Autowired
        private WargaRepository wargaRepo;
        @Autowired
        private PetugasRepository petugasRepo;

        public List<Warga> listWarga() {
                return wargaRepo.findAll();
        }

        public List<Petugas> listPetugas() {
                return petugasRepo.findAll();
        }

        public void toggleWarga(String nik, String emailAdmin) {
                Warga w = wargaRepo.findById(nik).orElseThrow();
                w.setStatusKeaktifan(w.getStatusKeaktifan() == StatusKeaktifan.aktif
                                ? StatusKeaktifan.non_aktif
                                : StatusKeaktifan.aktif);
                w.setUpdatedByAdmin(adminRepo.findByEmail(emailAdmin).orElse(null));
                wargaRepo.save(w);
        }

        public void togglePetugas(Integer idPetugas, String emailAdmin) {
                Petugas p = petugasRepo.findById(idPetugas).orElseThrow();
                p.setStatusKeaktifan(p.getStatusKeaktifan() == StatusKeaktifan.aktif
                                ? StatusKeaktifan.non_aktif
                                : StatusKeaktifan.aktif);
                p.setUpdatedByAdmin(adminRepo.findByEmail(emailAdmin).orElse(null));
                petugasRepo.save(p);
        }
}