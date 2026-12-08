// package simurban.services;

// import simurban.models.enums.StatusKeaktifan;
// import simurban.models.orang.Warga;
// import simurban.repositories.orang.*;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.*;
// import org.mockito.junit.jupiter.MockitoExtension;
// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class AuthServiceTest {
//     @Mock WargaRepository wargaRepository;
//     @Mock PetugasRepository petugasRepository;
//     @Mock AdminRepository adminRepository;
//     @InjectMocks AuthService service;

//     @Test void registerWarga_dataValidDisimpanDanDinormalisasi() {
//         Warga result=service.registerWarga(" 1234567890123456 "," Budi "," BUDI@MAIL.COM ","pw"," 081234567890 ");
//         assertEquals("1234567890123456",result.getNik());
//         assertEquals("Budi",result.getNama());
//         assertEquals("budi@mail.com",result.getEmail());
//         assertEquals(StatusKeaktifan.aktif,result.getStatus_keaktifan());
//         verify(wargaRepository).save(any(Warga.class));
//     }
//     @Test void registerWarga_nikSudahAdaMelemparException() {
//         when(wargaRepository.existsById("3273010101010001")).thenReturn(true);
//         assertThrows(IllegalArgumentException.class,()->service.registerWarga("3273010101010001","Budi","b@mail.com","pw",null));
//         verify(wargaRepository,never()).save(any());
//     }
//     @Test void registerWarga_emailSudahDipakaiMelemparException() {
//         when(wargaRepository.existsById("3273010101010001")).thenReturn(false);
//         when(adminRepository.existsByEmail("b@mail.com")).thenReturn(false);
//         when(petugasRepository.existsByEmail("b@mail.com")).thenReturn(true);
//         assertThrows(IllegalArgumentException.class,()->service.registerWarga("3273010101010001","Budi","b@mail.com","pw",null));
//         verify(wargaRepository,never()).save(any());
//     }
//     @Test void normalisasiTelepon_nullDanKosongMenjadiNull() {
//         assertNull(AuthService.normalisasiTelepon(null));
//         assertNull(AuthService.normalisasiTelepon("  "));
//         assertEquals("08123",AuthService.normalisasiTelepon(" 08123 "));
//     }
// }
