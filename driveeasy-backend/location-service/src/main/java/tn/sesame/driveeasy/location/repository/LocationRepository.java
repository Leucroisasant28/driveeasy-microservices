package tn.sesame.driveeasy.location.repository;

import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.location.model.StatutLocation;
import tn.sesame.driveeasy.location.model.Location;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class LocationRepository {
    private final Map<Long, Location> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public List<Location> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Location> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Location save(Location location) {
        if (location.getId() == null) {
            location.setId(idSequence.getAndIncrement());
        }
        store.put(location.getId(), location);
        return location;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public List<Location> findByClientId(Long clientId) {
        return store.values().stream()
                .filter(l -> l.getClientId() != null && l.getClientId().equals(clientId))
                .collect(Collectors.toList());
    }

    public List<Location> findByVehiculeId(Long vehiculeId) {
        return store.values().stream()
                .filter(l -> l.getVehiculeId() != null && l.getVehiculeId().equals(vehiculeId))
                .collect(Collectors.toList());
    }

    public long countTermineesByClientId(Long clientId) {
        return store.values().stream()
                .filter(l -> l.getClientId() != null && l.getClientId().equals(clientId))
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .count();
    }

    public List<Location> search(StatutLocation statut, Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        return store.values().stream()
                .filter(l -> {
                    if (statut != null && l.getStatut() != statut) return false;
                    if (clientId != null && !clientId.equals(l.getClientId())) return false;
                    if (vehiculeId != null && !vehiculeId.equals(l.getVehiculeId())) return false;
                    if (dateDebut != null && l.getDateDebut() != null && l.getDateDebut().isBefore(dateDebut)) return false;
                    if (dateFin != null && l.getDateFinPrevue() != null && l.getDateFinPrevue().isAfter(dateFin)) return false;
                    return true;
                })
                .sorted(Comparator.comparing(Location::getDateCreation, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }
}
