package tn.sesame.driveeasy.vehicule.repository;

import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.vehicule.model.Carburant;
import tn.sesame.driveeasy.vehicule.model.StatutVehicule;
import tn.sesame.driveeasy.vehicule.model.Vehicule;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class VehiculeRepository {
    private final Map<Long, Vehicule> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public List<Vehicule> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Vehicule> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Vehicule> findByImmatriculation(String immatriculation) {
        if (immatriculation == null) return Optional.empty();
        return store.values().stream()
                .filter(v -> v.getImmatriculation() != null && v.getImmatriculation().equalsIgnoreCase(immatriculation.trim()))
                .findFirst();
    }

    public Vehicule save(Vehicule vehicule) {
        if (vehicule.getId() == null) {
            vehicule.setId(idSequence.getAndIncrement());
        }
        store.put(vehicule.getId(), vehicule);
        return vehicule;
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    public boolean existsByImmatriculation(String immatriculation) {
        return findByImmatriculation(immatriculation).isPresent();
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public List<Vehicule> search(String categorie, Carburant carburant, StatutVehicule statut, BigDecimal prixMax) {
        return store.values().stream()
                .filter(v -> {
                    if (categorie != null && !categorie.isBlank()) {
                        String catLower = categorie.toLowerCase();
                        boolean matchMarque = v.getMarque() != null && v.getMarque().toLowerCase().contains(catLower);
                        boolean matchModele = v.getModele() != null && v.getModele().toLowerCase().contains(catLower);
                        if (!matchMarque && !matchModele) return false;
                    }
                    if (carburant != null && v.getCarburant() != carburant) {
                        return false;
                    }
                    if (statut != null && v.getStatut() != statut) {
                        return false;
                    }
                    if (prixMax != null && v.getPrixJournalier() != null && v.getPrixJournalier().compareTo(prixMax) > 0) {
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public List<Vehicule> findDisponibles() {
        return store.values().stream()
                .filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE)
                .collect(Collectors.toList());
    }
}
