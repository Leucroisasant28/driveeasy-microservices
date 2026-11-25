package tn.sesame.driveeasy.vehicule.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.sesame.driveeasy.vehicule.model.BoiteVitesse;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.model.Vehicule;
import tn.sesame.driveeasy.vehicule.repository.VehiculeRepository;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final VehiculeRepository repository;

    public DataInitializer(VehiculeRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }

        repository.save(new Vehicule(
                null,
                "220-TN-1044",
                "Renault",
                "Clio 5",
                2023,
                "Gris Titanium",
                Carburant.ESSENCE,
                BoiteVitesse.MANUELLE,
                5,
                24500,
                new BigDecimal("85.00"),
                StatutVehicule.DISPONIBLE,
                "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?w=800&auto=format&fit=crop&q=80"
        ));

        repository.save(new Vehicule(
                null,
                "215-TN-5521",
                "Peugeot",
                "208 GT",
                2023,
                "Jaune Faro",
                Carburant.ESSENCE,
                BoiteVitesse.AUTOMATIQUE,
                5,
                18200,
                new BigDecimal("95.00"),
                StatutVehicule.DISPONIBLE,
                "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?w=800&auto=format&fit=crop&q=80"
        ));

        repository.save(new Vehicule(
                null,
                "230-TN-8890",
                "Volkswagen",
                "Golf 8 R-Line",
                2024,
                "Noir Intense",
                Carburant.DIESEL,
                BoiteVitesse.AUTOMATIQUE,
                5,
                12000,
                new BigDecimal("130.00"),
                StatutVehicule.DISPONIBLE,
                "https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=800&auto=format&fit=crop&q=80"
        ));

        repository.save(new Vehicule(
                null,
                "210-TN-3312",
                "Tesla",
                "Model 3",
                2024,
                "Blanc Nacré",
                Carburant.ELECTRIQUE,
                BoiteVitesse.AUTOMATIQUE,
                5,
                9500,
                new BigDecimal("180.00"),
                StatutVehicule.DISPONIBLE,
                "https://images.unsplash.com/photo-1560958089-b8a1929cea89?w=800&auto=format&fit=crop&q=80"
        ));

        repository.save(new Vehicule(
                null,
                "198-TN-7764",
                "Mercedes-Benz",
                "Classe A 200",
                2022,
                "Argent Polaire",
                Carburant.HYBRIDE,
                BoiteVitesse.AUTOMATIQUE,
                5,
                38000,
                new BigDecimal("150.00"),
                StatutVehicule.LOUE,
                "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?w=800&auto=format&fit=crop&q=80"
        ));

        repository.save(new Vehicule(
                null,
                "205-TN-6641",
                "Toyota",
                "Yaris Cross Hybrid",
                2023,
                "Bleu Nuit",
                Carburant.HYBRIDE,
                BoiteVitesse.AUTOMATIQUE,
                5,
                29000,
                new BigDecimal("90.00"),
                StatutVehicule.MAINTENANCE,
                "https://images.unsplash.com/photo-1590362891991-f776e747a588?w=800&auto=format&fit=crop&q=80"
        ));
    }
}
