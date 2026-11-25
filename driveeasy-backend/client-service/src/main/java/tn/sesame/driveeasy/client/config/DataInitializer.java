package tn.sesame.driveeasy.client.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.sesame.driveeasy.client.model.CategorieClient;
import tn.sesame.driveeasy.client.model.Client;
import tn.sesame.driveeasy.client.repository.ClientRepository;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ClientRepository repository;

    public DataInitializer(ClientRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }

        // Client 1 - VIP (Permis valide, adulte)
        repository.save(new Client(
                null,
                "09876543",
                "Ben Romdhane",
                "Ahmed",
                LocalDate.of(1988, 5, 14),
                "ahmed.br@driveeasy.tn",
                "+216 98 123 456",
                "Les Berges du Lac 2, Tunis",
                "P-1988-54321",
                LocalDate.of(2028, 12, 31),
                CategorieClient.VIP,
                LocalDate.of(2023, 1, 15)
        ));

        // Client 2 - FIDELE (Permis valide, adulte)
        repository.save(new Client(
                null,
                "07654321",
                "Trabelsi",
                "Sarra",
                LocalDate.of(1995, 9, 23),
                "sarra.trabelsi@gmail.com",
                "+216 22 456 789",
                "Ennasr 2, Ariana",
                "P-1995-12345",
                LocalDate.of(2027, 6, 30),
                CategorieClient.FIDELE,
                LocalDate.of(2023, 6, 10)
        ));

        // Client 3 - STANDARD (Permis valide, adulte)
        repository.save(new Client(
                null,
                "11223344",
                "Gharbi",
                "Youssef",
                LocalDate.of(2001, 3, 11),
                "youssef.gharbi@yahoo.fr",
                "+216 55 789 123",
                "Centre Urbain Nord, Tunis",
                "P-2001-99887",
                LocalDate.of(2029, 8, 15),
                CategorieClient.STANDARD,
                LocalDate.of(2024, 2, 20)
        ));

        // Client 4 - STANDARD avec Permis expiré (pour démonstration du contrôle d'éligibilité)
        repository.save(new Client(
                null,
                "08445566",
                "Mansour",
                "Karim",
                LocalDate.of(1992, 11, 4),
                "karim.mansour@outlook.com",
                "+216 29 111 222",
                "Menzah 9, Tunis",
                "P-1992-44556",
                LocalDate.of(2023, 5, 1), // Expiré!
                CategorieClient.STANDARD,
                LocalDate.of(2024, 5, 5)
        ));

        // Client 5 - Trop jeune (< 21 ans)
        repository.save(new Client(
                null,
                "14556677",
                "Bouazizi",
                "Cyrine",
                LocalDate.of(2007, 7, 20), // 19 ans
                "cyrine.b@gmail.com",
                "+216 20 333 444",
                "La Marsa, Tunis",
                "P-2007-33445",
                LocalDate.of(2030, 1, 1),
                CategorieClient.STANDARD,
                LocalDate.of(2024, 8, 1)
        ));
    }
}
