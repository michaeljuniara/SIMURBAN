package com.simurban.simurban.services;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import com.simurban.simurban.models.orang.Warga;
import com.simurban.simurban.repositories.orang.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final WargaRepository wargaRepository;
    private final PetugasRepository petugasRepository;
    private final AdminRepository adminRepository;

    @Transactional
    public Warga registerWarga(String nik, String nama, String email, String password, String noTelepon) {
        String cleanNik = nik != null ? nik.trim() : "";
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        String cleanTelp = normalisasiTelepon(noTelepon);

        if (wargaRepository.existsById(cleanNik)) {
            throw new IllegalArgumentException("NIK sudah terdaftar di sistem");
        }
        if (isEmailSudahTerdaftar(cleanEmail)) {
            throw new IllegalArgumentException("Email sudah digunakan oleh akun lain");
        }
        if (cleanTelp != null && isTeleponSudahTerdaftar(cleanTelp)) {
            throw new IllegalArgumentException("Nomor telepon sudah terdaftar");
        }

        Warga wargaBaru = Warga.builder()
                .nik(cleanNik)
                .nama(nama.trim())
                .email(cleanEmail)
                .password(password)
                .no_telepon(cleanTelp)
                .status_keaktifan(StatusKeaktifan.aktif)
                .build();

        return wargaRepository.save(wargaBaru);
    }

    public boolean isEmailSudahTerdaftar(String email) {
        return adminRepository.existsByEmail(email)
                || petugasRepository.existsByEmail(email)
                || wargaRepository.existsByEmail(email);
    }

    public boolean isTeleponSudahTerdaftar(String noTelepon) {
        return adminRepository.findAll().stream().anyMatch(a -> noTelepon.equals(a.getNo_telepon()))
                || petugasRepository.findAll().stream().anyMatch(p -> noTelepon.equals(p.getNo_telepon()))
                || wargaRepository.findAll().stream().anyMatch(w -> noTelepon.equals(w.getNo_telepon()));
    }

    public static String normalisasiTelepon(String noTelepon) {
        if (noTelepon == null || noTelepon.trim().isEmpty()) {
            return null;
        }
        return noTelepon.trim();
    }
}