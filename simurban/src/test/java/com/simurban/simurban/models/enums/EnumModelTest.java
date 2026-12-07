package com.simurban.simurban.models.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnumModelTest {
    @Test void statusKeaktifan_memilikiDuaStatus() { assertArrayEquals(new StatusKeaktifan[]{StatusKeaktifan.aktif, StatusKeaktifan.non_aktif}, StatusKeaktifan.values()); }
    @Test void statusLaporan_memilikiEmpatStatus() { assertEquals(4, StatusLaporan.values().length); }
    @Test void statusPengumuman_memilikiDuaStatus() { assertEquals(2, StatusPengumuman.values().length); }
    @Test void tingkatKeparahan_memilikiTigaTingkat() { assertEquals(3, TingkatKeparahanBencana.values().length); }
    @Test void tipeBencana_memilikiEmpatTipe() { assertEquals(4, TipeBencana.values().length); }
}
