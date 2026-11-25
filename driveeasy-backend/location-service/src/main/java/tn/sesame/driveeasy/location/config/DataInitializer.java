package tn.sesame.driveeasy.location.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.sesame.driveeasy.location.model.Location;
import tn.sesame.driveeasy.location.model.StatutLocation;
import tn.sesame.driveeasy.location.repository.LocationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final LocationRepository repository;

    public DataInitializer(LocationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }

        LocalDate today = LocalDate.now();

        // Location 1: Terminée la semaine dernière (Client 1 - VIP, Véhicule 1 - Clio 5)
        // 4 jours à 85.00 EUR = 340.00 EUR - 10% VIP = 306.00 EUR
        repository.save(new Location(
                null,
                1L,
                1L,
                today.minusDays(10),
                today.minusDays(6),
                today.minusDays(6),
                24000,
                24500,
                new BigDecimal("85.00"),
                new BigDecimal("306.00"),
                BigDecimal.ZERO,
                StatutLocation.TERMINEE,
                LocalDateTime.now().minusDays(11)
        ));

        // Location 2: Terminée avec pénalité de retard (Client 2 - FIDELE, Véhicule 3 - Golf 8)
        // 3 jours prévus à 130.00 EUR = 390.00 EUR - 5% = 370.50 EUR + 1 jour retard pénalité 195.00 EUR = 565.50 EUR
        repository.save(new Location(
                null,
                2L,
                3L,
                today.minusDays(7),
                today.minusDays(4),
                today.minusDays(3),
                11500,
                12000,
                new BigDecimal("130.00"),
                new BigDecimal("565.50"),
                new BigDecimal("195.00"),
                StatutLocation.TERMINEE,
                LocalDateTime.now().minusDays(8)
        ));

        // Location 3: En cours (Client 1 - VIP, Véhicule 5 - Mercedes Classe A)
        repository.save(new Location(
                null,
                1L,
                5L,
                today.minusDays(2),
                today.plusDays(3),
                null,
                38000,
                null,
                new BigDecimal("150.00"),
                new BigDecimal("675.00"),
                BigDecimal.ZERO,
                StatutLocation.EN_COURS,
                LocalDateTime.now().minusDays(3)
        ));

        // Location 4: Réservée (Client 3 - STANDARD, Véhicule 2 - Peugeot 208)
        repository.save(new Location(
                null,
                3L,
                2L,
                today.plusDays(1),
                today.plusDays(5),
                null,
                18200,
                null,
                new BigDecimal("95.00"),
                new BigDecimal("380.00"),
                BigDecimal.ZERO,
                StatutLocation.RESERVEE,
                LocalDateTime.now().minusHours(4)
        ));
    }
}
