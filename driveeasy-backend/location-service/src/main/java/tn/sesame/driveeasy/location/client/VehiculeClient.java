package tn.sesame.driveeasy.location.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tn.sesame.driveeasy.location.dto.external.StatutUpdateDto;
import tn.sesame.driveeasy.location.dto.external.VehiculeDto;

@FeignClient(name = "vehicule-service")
public interface VehiculeClient {

    @GetMapping("/vehicules/{id}")
    VehiculeDto getVehiculeById(@PathVariable("id") Long id);

    @PatchMapping("/vehicules/{id}/statut")
    VehiculeDto updateStatut(@PathVariable("id") Long id, @RequestBody StatutUpdateDto request);
}
