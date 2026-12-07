package com.simurban.simurban.repositories.orang;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class OrangRepositoryContractTest {
    @Test void warga_repositoryMenyediakanQueryCustom() throws Exception {
        assertEquals(Optional.class, WargaRepository.class.getMethod("findByEmail", String.class).getReturnType());
        assertEquals(boolean.class, WargaRepository.class.getMethod("existsByNik", String.class).getReturnType());
        assertEquals(boolean.class, WargaRepository.class.getMethod("existsByNoTelepon", String.class).getReturnType());
        assertEquals(java.util.List.class, WargaRepository.class.getMethod("findByStatusKeaktifan", StatusKeaktifan.class).getReturnType());
    }
    @Test void admin_repositoryMenyediakanQueryEmailDanTelepon() throws Exception {
        assertEquals(Optional.class, AdminRepository.class.getMethod("findByEmail", String.class).getReturnType());
        assertEquals(boolean.class, AdminRepository.class.getMethod("existsByNoTelepon", String.class).getReturnType());
    }
    @Test void petugas_repositoryMenyediakanFilterStatus() throws Exception {
        assertEquals(java.util.List.class, PetugasRepository.class.getMethod("findByStatusKeaktifan", StatusKeaktifan.class).getReturnType());
        assertEquals(boolean.class, PetugasRepository.class.getMethod("existsByNoTelepon", String.class).getReturnType());
    }
}
