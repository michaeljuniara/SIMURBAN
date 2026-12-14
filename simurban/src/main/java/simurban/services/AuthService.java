package simurban.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import simurban.models.enums.StatusKeaktifan;
import simurban.models.orang.*;
import simurban.repositories.orang.*;

@Service
public class AuthService {

    @Autowired private AdminRepository adminRepo;
    @Autowired private PetugasRepository petugasRepo;
    @Autowired private WargaRepository wargaRepo;

    public record LoginInfo(String role, String email) {}
    public record ProfilInfo(String backUrl, String label, Object id, String nama, String email, String noTelepon) {}

    public LoginInfo login(String email, String password) {
        String e = email.trim();

        var admin = adminRepo.findByEmail(e);
        if (admin.isPresent() && admin.get().getPassword().equals(password)) {
            return new LoginInfo("ADMIN", e);
        }

        var petugas = petugasRepo.findByEmail(e);
        if (petugas.isPresent() && petugas.get().getPassword().equals(password)) {
            if (petugas.get().getStatusKeaktifan() != StatusKeaktifan.aktif) {
                throw new IllegalArgumentException("Akun petugas non-aktif.");
            }
            return new LoginInfo("PETUGAS", e);
        }

        var warga = wargaRepo.findByEmail(e);
        if (warga.isPresent() && warga.get().getPassword().equals(password)) {
            if (warga.get().getStatusKeaktifan() != StatusKeaktifan.aktif) {
                throw new IllegalArgumentException("Akun warga non-aktif.");
            }
            return new LoginInfo("WARGA", e);
        }

        throw new IllegalArgumentException("Email atau password salah.");
    }

    public void registerWarga(String nik, String nama, String email, String password, String noTelepon) {
        if (wargaRepo.existsById(nik.trim()) || wargaRepo.findByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException("NIK atau email sudah terdaftar.");
        }
        wargaRepo.save(Warga.builder()
                .nik(nik.trim())
                .nama(nama.trim())
                .email(email.trim())
                .password(password)
                .noTelepon(noTelepon == null || noTelepon.isBlank() ? null : noTelepon.trim())
                .statusKeaktifan(StatusKeaktifan.aktif)
                .build());
    }

    public ProfilInfo getProfil(String role, String email) {
        if ("ADMIN".equals(role)) {
            Admin a = adminRepo.findByEmail(email).orElseThrow();
            return new ProfilInfo("/admin/beranda", "ID Admin", a.getIdAdmin(), a.getNama(), a.getEmail(), a.getNoTelepon());
        }
        if ("PETUGAS".equals(role)) {
            Petugas p = petugasRepo.findByEmail(email).orElseThrow();
            return new ProfilInfo("/petugas/beranda", "ID Petugas", p.getIdPetugas(), p.getNama(), p.getEmail(), p.getNoTelepon());
        }
        Warga w = wargaRepo.findByEmail(email).orElseThrow();
        return new ProfilInfo("/", "NIK", w.getNik(), w.getNama(), w.getEmail(), w.getNoTelepon());
    }

    public void updateProfil(String role, String oldEmail, String nama, String email, String noTelepon, String passwordBaru) {
        String telp = (noTelepon == null || noTelepon.isBlank()) ? null : noTelepon.trim();
        if ("ADMIN".equals(role)) {
            Admin a = adminRepo.findByEmail(oldEmail).orElseThrow();
            a.setNama(nama.trim());
            a.setEmail(email.trim());
            a.setNoTelepon(telp);
            if (passwordBaru != null && !passwordBaru.isBlank()) a.setPassword(passwordBaru);
            adminRepo.save(a);
        } else if ("PETUGAS".equals(role)) {
            Petugas p = petugasRepo.findByEmail(oldEmail).orElseThrow();
            p.setNama(nama.trim());
            p.setEmail(email.trim());
            p.setNoTelepon(telp);
            if (passwordBaru != null && !passwordBaru.isBlank()) p.setPassword(passwordBaru);
            petugasRepo.save(p);
        } else {
            Warga w = wargaRepo.findByEmail(oldEmail).orElseThrow();
            w.setNama(nama.trim());
            w.setEmail(email.trim());
            w.setNoTelepon(telp);
            if (passwordBaru != null && !passwordBaru.isBlank()) w.setPassword(passwordBaru);
            wargaRepo.save(w);
        }
    }
}