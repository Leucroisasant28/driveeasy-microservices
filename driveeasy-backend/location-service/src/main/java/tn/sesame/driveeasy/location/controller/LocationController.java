package tn.sesame.driveeasy.location.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.sesame.driveeasy.location.dto.*;
import tn.sesame.driveeasy.location.model.Location;
import tn.sesame.driveeasy.location.model.StatutLocation;
import tn.sesame.driveeasy.location.service.LocationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<List<Location>> getLocations(
            @RequestParam(required = false) StatutLocation statut,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long vehiculeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(locationService.getLocations(statut, clientId, vehiculeId, dateDebut, dateFin));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationDetailDto> getLocationDetail(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.getLocationDetail(id));
    }

    @PostMapping
    public ResponseEntity<Location> createReservation(@Valid @RequestBody LocationRequest request) {
        Location created = locationService.createReservation(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PostMapping("/simulation")
    public ResponseEntity<SimulationResponse> simulatePrice(@Valid @RequestBody SimulationRequest request) {
        return ResponseEntity.ok(locationService.simulatePrice(request));
    }

    @PatchMapping("/{id}/depart")
    public ResponseEntity<Location> demarrerLocation(@PathVariable Long id, @RequestBody(required = false) DepartRequest request) {
        return ResponseEntity.ok(locationService.demarrerLocation(id, request));
    }

    @PatchMapping("/{id}/retour")
    public ResponseEntity<Location> retournerLocation(@PathVariable Long id, @Valid @RequestBody RetourRequest request) {
        return ResponseEntity.ok(locationService.retournerLocation(id, request));
    }

    @PatchMapping("/{id}/annulation")
    public ResponseEntity<Location> annulerLocation(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.annulerLocation(id));
    }

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesDto> getStatistiques() {
        return ResponseEntity.ok(locationService.getStatistiques());
    }
}
