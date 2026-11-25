package tn.sesame.driveeasy.location.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.sesame.driveeasy.location.client.ClientClient;
import tn.sesame.driveeasy.location.client.VehiculeClient;
import tn.sesame.driveeasy.location.dto.*;
import tn.sesame.driveeasy.location.dto.external.*;
import tn.sesame.driveeasy.location.exception.BadRequestException;
import tn.sesame.driveeasy.location.exception.ConflictException;
import tn.sesame.driveeasy.location.exception.ResourceNotFoundException;
import tn.sesame.driveeasy.location.model.Location;
import tn.sesame.driveeasy.location.model.StatutLocation;
import tn.sesame.driveeasy.location.repository.LocationRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final LocationRepository repository;
    private final VehiculeClient vehiculeClient;
    private final ClientClient clientClient;

    public LocationService(LocationRepository repository, VehiculeClient vehiculeClient, ClientClient clientClient) {
        this.repository = repository;
        this.vehiculeClient = vehiculeClient;
        this.clientClient = clientClient;
    }

    public List<Location> getLocations(StatutLocation statut, Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        return repository.search(statut, clientId, vehiculeId, dateDebut, dateFin);
    }

    public Location getLocationById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location introuvable avec l'ID: " + id));
    }

    public LocationDetailDto getLocationDetail(Long id) {
        Location location = getLocationById(id);
        LocationDetailDto dto = new LocationDetailDto();
        dto.setId(location.getId());
        dto.setClientId(location.getClientId());
        dto.setVehiculeId(location.getVehiculeId());
        dto.setDateDebut(location.getDateDebut());
        dto.setDateFinPrevue(location.getDateFinPrevue());
        dto.setDateRetourEffectif(location.getDateRetourEffectif());
        dto.setKmDepart(location.getKmDepart());
        dto.setKmRetour(location.getKmRetour());
        dto.setPrixJournalierApplique(location.getPrixJournalierApplique());
        dto.setMontantTotal(location.getMontantTotal());
        dto.setPenalite(location.getPenalite());
        dto.setStatut(location.getStatut());
        dto.setDateCreation(location.getDateCreation());

        try {
            ClientDto client = clientClient.getClientById(location.getClientId());
            dto.setClient(client);
        } catch (Exception e) {
            log.warn("Impossible de récupérer les détails du client ID {}: {}", location.getClientId(), e.getMessage());
        }

        try {
            VehiculeDto vehicule = vehiculeClient.getVehiculeById(location.getVehiculeId());
            dto.setVehicule(vehicule);
        } catch (Exception e) {
            log.warn("Impossible de récupérer les détails du véhicule ID {}: {}", location.getVehiculeId(), e.getMessage());
        }

        return dto;
    }

    public SimulationResponse simulatePrice(SimulationRequest request) {
        validateDates(request.getDateDebut(), request.getDateFinPrevue());

        ClientDto client = getClientSafely(request.getClientId());
        VehiculeDto vehicule = getVehiculeSafely(request.getVehiculeId());

        long days = ChronoUnit.DAYS.between(request.getDateDebut(), request.getDateFinPrevue());
        if (days <= 0) days = 1;

        BigDecimal dailyPrice = vehicule.getPrixJournalier() != null ? vehicule.getPrixJournalier() : BigDecimal.valueOf(100);
        BigDecimal montantBrut = dailyPrice.multiply(BigDecimal.valueOf(days));

        String category = client.getCategorieClient() != null ? client.getCategorieClient() : "STANDARD";
        BigDecimal discountRate = BigDecimal.ZERO;
        if ("VIP".equalsIgnoreCase(category)) {
            discountRate = new BigDecimal("0.10"); // 10%
        } else if ("FIDELE".equalsIgnoreCase(category)) {
            discountRate = new BigDecimal("0.05"); // 5%
        }

        BigDecimal discountAmount = montantBrut.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = montantBrut.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);

        return new SimulationResponse(days, dailyPrice, montantBrut, discountRate, discountAmount, total, category);
    }

    public Location createReservation(LocationRequest request) {
        validateDates(request.getDateDebut(), request.getDateFinPrevue());

        // 1. Vérifier éligibilité client
        try {
            EligibiliteDto eligibilite = clientClient.checkEligibilite(request.getClientId());
            if (!eligibilite.isEligible()) {
                throw new BadRequestException("Réservation refusée : " + eligibilite.getMotif());
            }
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception e) {
            throw new BadRequestException("Impossible de vérifier l'éligibilité du client: " + e.getMessage());
        }

        // 2. Vérifier disponibilité véhicule
        VehiculeDto vehicule;
        try {
            vehicule = vehiculeClient.getVehiculeById(request.getVehiculeId());
            if ("MAINTENANCE".equalsIgnoreCase(vehicule.getStatut())) {
                throw new ConflictException("Le véhicule " + vehicule.getImmatriculation() + " est actuellement en MAINTENANCE.");
            }
        } catch (ConflictException ex) {
            throw ex;
        } catch (Exception e) {
            throw new BadRequestException("Impossible de vérifier le véhicule: " + e.getMessage());
        }

        // 3. Vérifier chevauchement sur les réservations en cours
        boolean isConflict = repository.findByVehiculeId(request.getVehiculeId()).stream()
                .filter(l -> l.getStatut() == StatutLocation.RESERVEE || l.getStatut() == StatutLocation.EN_COURS)
                .anyMatch(l -> datesOverlap(request.getDateDebut(), request.getDateFinPrevue(), l.getDateDebut(), l.getDateFinPrevue()));

        if (isConflict) {
            throw new ConflictException("Le véhicule est déjà réservé ou loué pour la période sélectionnée.");
        }

        // 4. Calculer le montant
        SimulationRequest simRequest = new SimulationRequest();
        simRequest.setClientId(request.getClientId());
        simRequest.setVehiculeId(request.getVehiculeId());
        simRequest.setDateDebut(request.getDateDebut());
        simRequest.setDateFinPrevue(request.getDateFinPrevue());
        SimulationResponse sim = simulatePrice(simRequest);

        Location location = new Location(
                null,
                request.getClientId(),
                request.getVehiculeId(),
                request.getDateDebut(),
                request.getDateFinPrevue(),
                null,
                vehicule.getKilometrage(),
                null,
                vehicule.getPrixJournalier(),
                sim.getMontantTotalEstime(),
                BigDecimal.ZERO,
                StatutLocation.RESERVEE,
                LocalDateTime.now()
        );

        return repository.save(location);
    }

    public Location demarrerLocation(Long id, DepartRequest request) {
        Location location = getLocationById(id);
        if (location.getStatut() != StatutLocation.RESERVEE) {
            throw new BadRequestException("Seule une réservation au statut 'RESERVEE' peut être démarrée. Statut actuel: " + location.getStatut());
        }

        // Transaction cohérente avec compensation:
        try {
            vehiculeClient.updateStatut(location.getVehiculeId(), new StatutUpdateDto("LOUE"));
        } catch (Exception e) {
            log.error("Échec de la mise à jour du statut véhicule vers LOUE: {}", e.getMessage());
            throw new BadRequestException("Impossible de démarrer la location : échec de communication avec vehicule-service (" + e.getMessage() + ")");
        }

        if (request != null && request.getKmDepart() != null && request.getKmDepart() >= 0) {
            location.setKmDepart(request.getKmDepart());
        }

        location.setStatut(StatutLocation.EN_COURS);
        return repository.save(location);
    }

    public Location retournerLocation(Long id, RetourRequest request) {
        Location location = getLocationById(id);
        if (location.getStatut() != StatutLocation.EN_COURS) {
            throw new BadRequestException("Seule une location au statut 'EN_COURS' peut faire l'objet d'un retour. Statut actuel: " + location.getStatut());
        }

        if (request.getKmRetour() < location.getKmDepart()) {
            throw new BadRequestException("Le kilométrage au retour (" + request.getKmRetour() + ") ne peut pas être inférieur au kilométrage de départ (" + location.getKmDepart() + ").");
        }

        LocalDate returnDate = request.getDateRetour() != null ? request.getDateRetour() : LocalDate.now();
        BigDecimal penalite = BigDecimal.ZERO;

        if (returnDate.isAfter(location.getDateFinPrevue())) {
            long lateDays = ChronoUnit.DAYS.between(location.getDateFinPrevue(), returnDate);
            if (lateDays > 0) {
                // Pénalité de retard : 1,5 * prix journalier par jour de retard
                BigDecimal daily = location.getPrixJournalierApplique() != null ? location.getPrixJournalierApplique() : BigDecimal.valueOf(100);
                penalite = daily.multiply(new BigDecimal("1.5")).multiply(BigDecimal.valueOf(lateDays)).setScale(2, RoundingMode.HALF_UP);
            }
        }

        location.setDateRetourEffectif(returnDate);
        location.setKmRetour(request.getKmRetour());
        location.setPenalite(penalite);
        location.setMontantTotal(location.getMontantTotal().add(penalite));
        location.setStatut(StatutLocation.TERMINEE);

        // Remettre véhicule à DISPONIBLE
        try {
            vehiculeClient.updateStatut(location.getVehiculeId(), new StatutUpdateDto("DISPONIBLE"));
        } catch (Exception e) {
            log.error("Avertissement: Impossible de remettre le véhicule en statut DISPONIBLE: {}", e.getMessage());
        }

        // Mettre à jour la fidélité du client si les seuils sont atteints
        try {
            long completedCount = repository.countTermineesByClientId(location.getClientId()) + 1;
            if (completedCount >= 15) {
                clientClient.updateCategorie(location.getClientId(), new CategorieUpdateDto("VIP"));
                log.info("Client ID {} promu au rang VIP suite à {} locations terminées.", location.getClientId(), completedCount);
            } else if (completedCount >= 5) {
                clientClient.updateCategorie(location.getClientId(), new CategorieUpdateDto("FIDELE"));
                log.info("Client ID {} promu au rang FIDELE suite à {} locations terminées.", location.getClientId(), completedCount);
            }
        } catch (Exception e) {
            log.warn("Impossible de mettre à jour le statut fidélité client: {}", e.getMessage());
        }

        return repository.save(location);
    }

    public Location annulerLocation(Long id) {
        Location location = getLocationById(id);
        if (location.getStatut() == StatutLocation.TERMINEE || location.getStatut() == StatutLocation.ANNULEE) {
            throw new BadRequestException("Une location terminée ou déjà annulée ne peut pas être annulée.");
        }

        if (location.getStatut() == StatutLocation.EN_COURS) {
            try {
                vehiculeClient.updateStatut(location.getVehiculeId(), new StatutUpdateDto("DISPONIBLE"));
            } catch (Exception e) {
                log.warn("Avertissement: Restauration du statut véhicule échouée lors de l'annulation: {}", e.getMessage());
            }
        }

        location.setStatut(StatutLocation.ANNULEE);
        return repository.save(location);
    }

    public StatistiquesDto getStatistiques() {
        List<Location> all = repository.findAll();

        BigDecimal caTotal = all.stream()
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .map(Location::getMontantTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDate now = LocalDate.now();
        BigDecimal caMois = all.stream()
                .filter(l -> l.getStatut() == StatutLocation.TERMINEE)
                .filter(l -> l.getDateRetourEffectif() != null &&
                        l.getDateRetourEffectif().getMonth() == now.getMonth() &&
                        l.getDateRetourEffectif().getYear() == now.getYear())
                .map(Location::getMontantTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long total = all.size();
        long enCours = all.stream().filter(l -> l.getStatut() == StatutLocation.EN_COURS).count();
        long reservees = all.stream().filter(l -> l.getStatut() == StatutLocation.RESERVEE).count();
        long terminees = all.stream().filter(l -> l.getStatut() == StatutLocation.TERMINEE).count();

        // Taux d'occupation estimé
        double tauxOccupation = total > 0 ? ((double) enCours / (double) Math.max(1, (enCours + reservees + terminees))) * 100.0 : 0.0;

        // Top véhicules
        Map<Long, Long> counts = all.stream()
                .collect(Collectors.groupingBy(Location::getVehiculeId, Collectors.counting()));

        List<StatistiquesDto.TopVehiculeDto> topList = counts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    String label = "Véhicule #" + e.getKey();
                    String immat = "N/A";
                    try {
                        VehiculeDto v = vehiculeClient.getVehiculeById(e.getKey());
                        label = v.getMarque() + " " + v.getModele();
                        immat = v.getImmatriculation();
                    } catch (Exception ignored) {}
                    return new StatistiquesDto.TopVehiculeDto(e.getKey(), immat, label, e.getValue());
                })
                .collect(Collectors.toList());

        StatistiquesDto stats = new StatistiquesDto();
        stats.setChiffreAffairesTotal(caTotal);
        stats.setChiffreAffairesMois(caMois);
        stats.setTotalLocations(total);
        stats.setLocationsEnCours(enCours);
        stats.setLocationsReservees(reservees);
        stats.setLocationsTerminees(terminees);
        stats.setTauxOccupation(Math.round(tauxOccupation * 10.0) / 10.0);
        stats.setTopVehicules(topList);

        return stats;
    }

    private void validateDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new BadRequestException("Les dates de début et de fin sont obligatoires.");
        }
        if (fin.isBefore(debut)) {
            throw new BadRequestException("La date de fin prévue (" + fin + ") ne peut pas être antérieure à la date de début (" + debut + ").");
        }
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !start1.isAfter(end2) && !start2.isAfter(end1);
    }

    private ClientDto getClientSafely(Long clientId) {
        try {
            return clientClient.getClientById(clientId);
        } catch (Exception e) {
            throw new BadRequestException("Client ID " + clientId + " introuvable via client-service (" + e.getMessage() + ")");
        }
    }

    private VehiculeDto getVehiculeSafely(Long vehiculeId) {
        try {
            return vehiculeClient.getVehiculeById(vehiculeId);
        } catch (Exception e) {
            throw new BadRequestException("Véhicule ID " + vehiculeId + " introuvable via vehicule-service (" + e.getMessage() + ")");
        }
    }
}
