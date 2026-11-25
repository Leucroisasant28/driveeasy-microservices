package tn.sesame.driveeasy.client.service;

import org.springframework.stereotype.Service;
import tn.sesame.driveeasy.client.dto.CategorieUpdateRequest;
import tn.sesame.driveeasy.client.dto.ClientRequest;
import tn.sesame.driveeasy.client.dto.EligibiliteResponse;
import tn.sesame.driveeasy.client.exception.ConflictException;
import tn.sesame.driveeasy.client.exception.ResourceNotFoundException;
import tn.sesame.driveeasy.client.model.CategorieClient;
import tn.sesame.driveeasy.client.model.Client;
import tn.sesame.driveeasy.client.repository.ClientRepository;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public List<Client> getClients(String query) {
        return repository.search(query);
    }

    public Client getClientById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'ID: " + id));
    }

    public Client createClient(ClientRequest request) {
        if (repository.findByCin(request.getCin()).isPresent()) {
            throw new ConflictException("Le CIN " + request.getCin() + " est déjà enregistré.");
        }
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("L'email " + request.getEmail() + " est déjà associé à un autre compte.");
        }
        if (repository.findByNumeroPermis(request.getNumeroPermis()).isPresent()) {
            throw new ConflictException("Le numéro de permis " + request.getNumeroPermis() + " existe déjà.");
        }

        Client client = new Client(
                null,
                request.getCin().trim().toUpperCase(),
                request.getNom().trim(),
                request.getPrenom().trim(),
                request.getDateNaissance(),
                request.getEmail().trim().toLowerCase(),
                request.getTelephone(),
                request.getAdresse(),
                request.getNumeroPermis().trim().toUpperCase(),
                request.getDateExpirationPermis(),
                request.getCategorieClient() != null ? request.getCategorieClient() : CategorieClient.STANDARD,
                LocalDate.now()
        );

        return repository.save(client);
    }

    public Client updateClient(Long id, ClientRequest request) {
        Client existing = getClientById(id);

        repository.findByCin(request.getCin()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ConflictException("Le CIN " + request.getCin() + " est déjà utilisé par un autre client.");
            }
        });

        repository.findByEmail(request.getEmail()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ConflictException("L'email " + request.getEmail() + " est déjà utilisé par un autre client.");
            }
        });

        repository.findByNumeroPermis(request.getNumeroPermis()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ConflictException("Le numéro de permis " + request.getNumeroPermis() + " est déjà utilisé par un autre client.");
            }
        });

        existing.setCin(request.getCin().trim().toUpperCase());
        existing.setNom(request.getNom().trim());
        existing.setPrenom(request.getPrenom().trim());
        existing.setDateNaissance(request.getDateNaissance());
        existing.setEmail(request.getEmail().trim().toLowerCase());
        existing.setTelephone(request.getTelephone());
        existing.setAdresse(request.getAdresse());
        existing.setNumeroPermis(request.getNumeroPermis().trim().toUpperCase());
        existing.setDateExpirationPermis(request.getDateExpirationPermis());
        if (request.getCategorieClient() != null) {
            existing.setCategorieClient(request.getCategorieClient());
        }

        return repository.save(existing);
    }

    public void deleteClient(Long id) {
        getClientById(id);
        repository.deleteById(id);
    }

    public EligibiliteResponse checkEligibilite(Long id) {
        Client client = getClientById(id);
        LocalDate today = LocalDate.now();

        int age = Period.between(client.getDateNaissance(), today).getYears();
        boolean permisValide = client.getDateExpirationPermis() != null && client.getDateExpirationPermis().isAfter(today);

        boolean eligible = age >= 21 && permisValide;
        String motif;
        if (!eligible) {
            if (age < 21 && !permisValide) {
                motif = "Client mineur ou âgé de moins de 21 ans (" + age + " ans) et permis de conduire expiré.";
            } else if (age < 21) {
                motif = "Le client a " + age + " ans. L'âge minimal légal requis pour louer est de 21 ans.";
            } else {
                motif = "Le permis de conduire a expiré le " + client.getDateExpirationPermis() + ".";
            }
        } else {
            motif = "Client éligible à la location.";
        }

        return new EligibiliteResponse(client.getId(), eligible, age, permisValide, motif);
    }

    public Client updateCategorie(Long id, CategorieUpdateRequest request) {
        Client client = getClientById(id);
        client.setCategorieClient(request.getCategorie());
        return repository.save(client);
    }
}
