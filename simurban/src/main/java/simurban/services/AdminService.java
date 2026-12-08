package simurban.services;

import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.*;
import simurban.repositories.orang.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final PetugasRepository petugasRepository;
    private final WargaRepository wargaRepository;

    @Transactional(readOnly = true)
    public List<Petugas> ambilSemuaPetugas() {
        return petugasRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Warga> ambilSemuaWarga() {
        return wargaRepository.findAll();
    }

    @Transactional
    public Warga ubahStatusWarga(String nikWarga, StatusKeaktifan statusBaru, String emailAdmin) {
        Admin admin = ambilAdminByEmail(emailAdmin);
        Warga warga = wargaRepository.findById(nikWarga)
                .orElseThrow(() -> new RuntimeException("Data warga dengan NIK " + nikWarga + " tidak ditemukan"));

        warga.setStatusKeaktifan(statusBaru);
        warga.setUpdatedByAdmin(admin);
        return wargaRepository.save(warga);
    }

    @Transactional
    public Petugas ubahStatusPetugas(Integer idPetugas, StatusKeaktifan statusBaru, String emailAdmin) {
        Admin admin = ambilAdminByEmail(emailAdmin);
        Petugas petugas = petugasRepository.findById(idPetugas)
                .orElseThrow(() -> new RuntimeException("Data petugas tidak ditemukan"));

        petugas.setStatusKeaktifan(statusBaru);
        petugas.setUpdatedByAdmin(admin);
        return petugasRepository.save(petugas);
    }

    private Admin ambilAdminByEmail(String emailAdmin) {
        return adminRepository.findByEmail(emailAdmin)
                .orElseThrow(() -> new RuntimeException("Akun admin tidak ditemukan"));
    }
}