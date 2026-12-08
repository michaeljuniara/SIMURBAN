package simurban.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import simurban.models.wilayah.*;
import simurban.repositories.wilayah.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests geographic hierarchy retrieval and the parent-child rules used when saving administrative areas. */
@ExtendWith(MockitoExtension.class)
class WilayahServiceTest {

    @Mock
    private ProvinsiRepository provinsiRepository; // Mock for province lookups and persistence.

    @Mock
    private KabupatenRepository kabupatenRepository; // Mock for district/county lookups and persistence.

    @Mock
    private KecamatanRepository kecamatanRepository; // Mock for subdistrict lookups and persistence.

    @Mock
    private DesaRepository desaRepository; // Mock for village lookups and persistence.

    @InjectMocks
    private WilayahService service; // Service under test with the four geographic repositories injected.

    @Test
    void ambilSemuaProvinsi_mengembalikanDaftarRepository() {
        // ARRANGE: Configure the province repository with one province.
        List<Provinsi> expected = List.of(Provinsi.builder().idProvinsi("32").nama("Jawa Barat").build());
        when(provinsiRepository.findAll()).thenReturn(expected);

        // ACT: Ask the service to retrieve all provinces.
        List<Provinsi> result = service.ambilSemuaProvinsi();

        // ASSERT: The list is returned unchanged.
        assertSame(expected, result);
    }

    @Test
    void ambilKabupatenByProvinsi_menggunakanIdProvinsi() {
        // ARRANGE: Prepare the list that belongs to province 32.
        List<Kabupaten> expected = List.of(Kabupaten.builder().idKabupaten("320101").nama("Kabupaten A").build());
        when(kabupatenRepository.findByIdProvinsi("32")).thenReturn(expected);

        // ACT: Retrieve counties/districts under province 32.
        List<Kabupaten> result = service.ambilKabupatenByProvinsi("32");

        // ASSERT: The province ID is passed to the correct repository method.
        assertSame(expected, result);
        verify(kabupatenRepository).findByIdProvinsi("32");
    }

    @Test
    void ambilKecamatanByKabupaten_menggunakanIdKabupaten() {
        // ARRANGE: Prepare the subdistricts belonging to county 320101.
        List<Kecamatan> expected = List.of(Kecamatan.builder().idKecamatan("32010101").nama("Kecamatan A").build());
        when(kecamatanRepository.findByIdKabupaten("320101")).thenReturn(expected);

        // ACT: Retrieve subdistricts under the selected county.
        List<Kecamatan> result = service.ambilKecamatanByKabupaten("320101");

        // ASSERT: The service passes the county ID to the correct repository query.
        assertSame(expected, result);
        verify(kecamatanRepository).findByIdKabupaten("320101");
    }

    @Test
    void ambilDesaByKecamatan_menggunakanIdKecamatan() {
        // ARRANGE: Prepare villages belonging to subdistrict 32010101.
        List<Desa> expected = List.of(Desa.builder().idDesa("3201010101001").nama("Desa A").build());
        when(desaRepository.findByIdKecamatan("32010101")).thenReturn(expected);

        // ACT: Retrieve villages for the selected subdistrict.
        List<Desa> result = service.ambilDesaByKecamatan("32010101");

        // ASSERT: The subdistrict ID reaches the village repository.
        assertSame(expected, result);
        verify(desaRepository).findByIdKecamatan("32010101");
    }

    @Test
    void ambilSemuaDesa_mengembalikanDaftarRepository() {
        // ARRANGE: Configure the village repository with a sample list.
        List<Desa> expected = List.of(Desa.builder().idDesa("3201010101001").nama("Desa A").build());
        when(desaRepository.findAll()).thenReturn(expected);

        // ACT: Retrieve all villages.
        List<Desa> result = service.ambilSemuaDesa();

        // ASSERT: The service returns the same list that the repository provided.
        assertSame(expected, result);
    }

    @Test
    void simpanProvinsi_memangkasIdDanNamaSebelumSave() {
        // ARRANGE: Configure save() to return the entity passed to it.
        when(provinsiRepository.save(any(Provinsi.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Save a province with whitespace around its ID and name.
        Provinsi result = service.simpanProvinsi(" 32 ", " Jawa Barat ");

        // ASSERT: The service trims both values before persisting the province.
        assertEquals("32", result.getIdProvinsi());
        assertEquals("Jawa Barat", result.getNama());
        verify(provinsiRepository).save(any(Provinsi.class));
    }

    @Test
    void simpanKabupaten_provinsiAdaBerhasilMenghubungkanParent() {
        // ARRANGE: Resolve province 32 and make the county repository return its saved argument.
        Provinsi parent = Provinsi.builder().idProvinsi("32").nama("Jawa Barat").build();
        when(provinsiRepository.findById("32")).thenReturn(Optional.of(parent));
        when(kabupatenRepository.save(any(Kabupaten.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Save a county under the existing province.
        Kabupaten result = service.simpanKabupaten("320101", "32", " Kabupaten A ");

        // ASSERT: The name is trimmed and the parent province reference is attached.
        assertEquals("Kabupaten A", result.getNama());
        assertSame(parent, result.getProvinsi());
    }

    @Test
    void simpanKabupaten_provinsiTidakAdaMelemparException() {
        // ARRANGE: The parent province ID cannot be resolved.
        when(provinsiRepository.findById("99")).thenReturn(Optional.empty());

        // ACT & ASSERT: A county cannot be saved without an existing parent province.
        assertThrows(RuntimeException.class, () -> service.simpanKabupaten("990101", "99", "Kabupaten"));
        verify(kabupatenRepository, never()).save(any(Kabupaten.class));
    }

    @Test
    void simpanKecamatan_kabupatenAdaBerhasilMenghubungkanParent() {
        // ARRANGE: Resolve the parent county and let the subdistrict repository echo its save argument.
        Kabupaten parent = Kabupaten.builder().idKabupaten("320101").nama("Kabupaten A").build();
        when(kabupatenRepository.findById("320101")).thenReturn(Optional.of(parent));
        when(kecamatanRepository.save(any(Kecamatan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Save a subdistrict within the existing county.
        Kecamatan result = service.simpanKecamatan("32010101", "320101", " Kecamatan A ");

        // ASSERT: The name is trimmed and the correct parent county is attached.
        assertEquals("Kecamatan A", result.getNama());
        assertSame(parent, result.getKabupaten());
    }

    @Test
    void simpanKecamatan_kabupatenTidakAdaMelemparException() {
        // ARRANGE: The selected parent county does not exist.
        when(kabupatenRepository.findById("999999")).thenReturn(Optional.empty());

        // ACT & ASSERT: The service rejects the subdistrict and does not save it.
        assertThrows(RuntimeException.class, () -> service.simpanKecamatan("99999901", "999999", "Kecamatan"));
        verify(kecamatanRepository, never()).save(any(Kecamatan.class));
    }

    @Test
    void simpanDesa_kecamatanAdaBerhasilMenghubungkanParent() {
        // ARRANGE: Resolve the parent subdistrict and make village save return its input entity.
        Kecamatan parent = Kecamatan.builder().idKecamatan("32010101").nama("Kecamatan A").build();
        when(kecamatanRepository.findById("32010101")).thenReturn(Optional.of(parent));
        when(desaRepository.save(any(Desa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT: Save a village under the selected subdistrict.
        Desa result = service.simpanDesa("3201010101001", "32010101", " Desa A ");

        // ASSERT: The name is trimmed and the parent subdistrict is set.
        assertEquals("Desa A", result.getNama());
        assertSame(parent, result.getKecamatan());
    }

    @Test
    void simpanDesa_kecamatanTidakAdaMelemparException() {
        // ARRANGE: The parent subdistrict ID is unknown.
        when(kecamatanRepository.findById("99999999")).thenReturn(Optional.empty());

        // ACT & ASSERT: A village cannot be persisted without an existing subdistrict.
        assertThrows(RuntimeException.class, () -> service.simpanDesa("9999999900001", "99999999", "Desa"));
        verify(desaRepository, never()).save(any(Desa.class));
    }

    @Test
    void hapusDesa_idAdaMenghapusData() {
        // ARRANGE: The repository confirms that the village exists.
        when(desaRepository.existsById("3201010101001")).thenReturn(true);

        // ACT: Request deletion of that village.
        service.hapusDesa("3201010101001");

        // ASSERT: The repository deletes the requested ID.
        verify(desaRepository).deleteById("3201010101001");
    }

    @Test
    void hapusDesa_idTidakAdaMelemparExceptionDanTidakMenghapus() {
        // ARRANGE: The repository reports that the village ID does not exist.
        when(desaRepository.existsById("3201010101001")).thenReturn(false);

        // ACT & ASSERT: The service throws and does not call deleteById().
        assertThrows(RuntimeException.class, () -> service.hapusDesa("3201010101001"));
        verify(desaRepository, never()).deleteById(anyString());
    }
}
