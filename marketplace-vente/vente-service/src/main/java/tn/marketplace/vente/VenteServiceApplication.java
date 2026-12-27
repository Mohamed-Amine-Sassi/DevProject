package tn.marketplace.vente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // nécessaire au relais Outbox
public class VenteServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(VenteServiceApplication.class, args);
    }
}
