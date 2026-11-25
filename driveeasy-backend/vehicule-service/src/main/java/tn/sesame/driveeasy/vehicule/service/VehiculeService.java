package tn.sesame.driveeasy.vehicule.service;

import org.springframework.stereotype.Service;
import tn.sesame.driveeasy.vehicule.dto.StatutUpdateRequest;
import tn.sesame.driveeasy.vehicule.dto.VehiculeRequest;
import tn.sesame.driveeasy.vehicule.exception.BadRequestException;
import tn.sesame.driveeasy.vehicule.exception.ConflictException;
import tn.sesame.driveeasy.vehicule.exception.ResourceNotFoundException;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.model.Vehicule;
import tn.sesame.driveeasy.vehicule.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class VehiculeService {
    private final VehiculeRepository repository;

    public VehiculeService(VehiculeRepository repository) {
        this.repository = repository;
    }

    public List<Vehicule> getVehicules(String categorie, Carburant carburant, StatutVehicule statut, BigDecimal prixMax) {
        if (categorie != null || carburant != null || statut != null || prixMax != null) {
            return repository.search(categorie, carburant, statut, prixMax);
        }
        return repository.findAll();
    }

    public Vehicule getVehiculeById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'ID: " + id));
    }

    public Vehicule createVehicule(VehiculeRequest request) {
        validateBusinessRules(null, request);

        if (repository.existsByImmatriculation(request.getImmatriculation())) {
            throw new ConflictException("L'immatriculation " + request.getImmatriculation() + " existe déjà.");
        }

        Vehicule vehicule = new Vehicule(
                null,
                request.getImmatriculation().trim().toUpperCase(),
                request.getMarque().trim(),
                request.getModele().trim(),
                request.getAnnee(),
                request.getCouleur(),
                request.getCarburant(),
                request.getBoite(),
                request.getNbPlaces(),
                request.getKilometrage(),
                request.getPrixJournalier(),
                request.getStatut() != null ? request.getStatut() : StatutVehicule.DISPONIBLE,
                request.getImageUrl() != null && !request.getImageUrl().isBlank()
                        ? request.getImageUrl()
                        : "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?w=800&auto=format&fit=crop&q=60"
        );

        return repository.save(vehicule);
    }

    public Vehicule updateVehicule(Long id, VehiculeRequest request) {
        Vehicule existing = getVehiculeById(id);
        validateBusinessRules(id, request);

        repository.findByImmatriculation(request.getImmatriculation()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ConflictException("L'immatriculation " + request.getImmatriculation() + " est déjà utilisée par un autre véhicule.");
            }
        });

        existing.setImmatriculation(request.getImmatriculation().trim().toUpperCase());
        existing.setMarque(request.getMarque().trim());
        existing.setModele(request.getModele().trim());
        existing.setAnnee(request.getAnnee());
        existing.setCouleur(request.getCouleur());
        existing.setCarburant(request.getCarburant());
        existing.setBoite(request.getBoite());
        existing.setNbPlaces(request.getNbPlaces());
        existing.setKilometrage(request.getKilometrage());
        existing.setPrixJournalier(request.getPrixJournalier());
        if (request.getStatut() != null) {
            existing.setStatut(request.getStatut());
        }
        if (request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
            existing.setImageUrl(request.getImageUrl());
        }

        return repository.save(existing);
    }

    public void deleteVehicule(Long id) {
        Vehicule existing = getVehiculeById(id);
        if (existing.getStatut() == StatutVehicule.LOUE) {
            throw new BadRequestException("Suppression refusée : le véhicule est actuellement loué.");
        }
        repository.deleteById(id);
    }

    public Vehicule updateStatut(Long id, StatutUpdateRequest request) {
        Vehicule existing = getVehiculeById(id);
        existing.setStatut(request.getStatut());
        return repository.save(existing);
    }

    public List<Vehicule> getVehiculesDisponibles(LocalDate dateDebut, LocalDate dateFin) {
        // Véhicules actuellement avec statut DISPONIBLE
        return repository.findDisponibles();
    }

    private void validateBusinessRules(Long currentId, VehiculeRequest request) {
        int currentYear = LocalDate.now().getYear();
        if (request.getAnnee() > currentYear) {
            throw new BadRequestException("L'année du véhicule (" + request.getAnnee() + ") doit être inférieure ou égale à l'année courante (" + currentYear + ").");
        }
        if (request.getPrixJournalier() == null || request.getPrixJournalier().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le prix journalier doit être strictement positif.");
        }
    }
}
