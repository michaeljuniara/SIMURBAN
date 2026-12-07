package com.simurban.simurban.models.orang;

import com.simurban.simurban.models.enums.StatusKeaktifan;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class OrangModelTest {
    private Validator validator;
    @BeforeEach void setUp() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }

    @Test void warga_nik16DigitValid() {
        Warga w = Warga.builder().nik("3273010101010001").nama("Budi").email("budi@mail.com")
            .password("secret").no_telepon("081234567890").status_keaktifan(StatusKeaktifan.aktif).build();
        assertTrue(validator.validate(w).isEmpty());
    }
    @Test void warga_nikKurangDari16Invalid() {
        Warga w = Warga.builder().nik("327301010101000").nama("Budi").email("budi@mail.com").password("secret").build();
        assertFalse(validator.validate(w).isEmpty());
    }
    @Test void warga_nikMengandungHurufInvalid() {
        Warga w = Warga.builder().nik("327301010101000A").nama("Budi").email("budi@mail.com").password("secret").build();
        assertFalse(validator.validate(w).isEmpty());
    }
    @Test void warga_emailTidakValid() {
        Warga w = Warga.builder().nik("3273010101010001").nama("Budi").email("bukan-email").password("secret").build();
        assertFalse(validator.validate(w).isEmpty());
    }
    @Test void warga_statusDefaultAktif() {
        Warga w = Warga.builder().nik("3273010101010001").nama("Budi").email("budi@mail.com").password("secret").build();
        assertEquals(StatusKeaktifan.aktif, w.getStatus_keaktifan());
    }
    @Test void admin_emailValid() {
        Admin a = Admin.builder().nama("Admin").email("admin@mail.com").password("secret").no_telepon("081234567890").build();
        assertTrue(validator.validate(a).isEmpty());
    }
    @Test void admin_emailTidakValid() {
        Admin a = Admin.builder().nama("Admin").email("admin-mail").password("secret").build();
        assertFalse(validator.validate(a).isEmpty());
    }
    @Test void petugas_nomorTeleponHarusDiawali08() {
        Petugas p = Petugas.builder().nama("Petugas").email("petugas@mail.com").password("secret")
            .no_telepon("62123456789").status_keaktifan(StatusKeaktifan.aktif).build();
        assertFalse(validator.validate(p).isEmpty());
    }
}
