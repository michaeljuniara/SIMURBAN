package simurban;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import simurban.services.AuthService;

@SpringBootApplication
public class SimurbanApplication {

	public static void main(String[] args) {
		SpringApplication.run(SimurbanApplication.class, args);
	}

	@Bean
	CommandLineRunner initData(AuthService authService) {
		return args -> {
			System.out.println(authService.isEmailSudahTerdaftar("scelerisque@petugas.simurban.com") ? 
			"berhasil coy" : "gagal anjay");
		};
	}
}