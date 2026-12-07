package com.simurban.simurban.models.foto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class FotoModelTest {
    private Validator validator;
    @BeforeEach void setUp() { validator = Validation.buildDefaultValidatorFactory().getValidator(); }

    @Test void foto_pathTerisiValid() {
        Foto foto = Foto.builder().foto("/uploads/bencana/foto.jpg").build();
        assertTrue(validator.validate(foto).isEmpty());
    }
    @Test void foto_pathKosongInvalid() {
        Foto foto = Foto.builder().foto(" ").build();
        assertFalse(validator.validate(foto).isEmpty());
    }
    @Test void foto_pathNullInvalid() {
        Foto foto = Foto.builder().foto(null).build();
        assertFalse(validator.validate(foto).isEmpty());
    }
}
