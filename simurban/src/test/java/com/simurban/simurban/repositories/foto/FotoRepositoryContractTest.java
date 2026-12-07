package com.simurban.simurban.repositories.foto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FotoRepositoryContractTest {
    @Test void fotoRepositoryTurunanJpaRepository() {
        assertTrue(org.springframework.data.jpa.repository.JpaRepository.class.isAssignableFrom(FotoRepository.class));
    }
}
