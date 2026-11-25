package tn.sesame.driveeasy.location.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tn.sesame.driveeasy.location.dto.external.CategorieUpdateDto;
import tn.sesame.driveeasy.location.dto.external.ClientDto;
import tn.sesame.driveeasy.location.dto.external.EligibiliteDto;

@FeignClient(name = "client-service")
public interface ClientClient {

    @GetMapping("/clients/{id}")
    ClientDto getClientById(@PathVariable("id") Long id);

    @GetMapping("/clients/{id}/eligibilite")
    EligibiliteDto checkEligibilite(@PathVariable("id") Long id);

    @PatchMapping("/clients/{id}/categorie")
    ClientDto updateCategorie(@PathVariable("id") Long id, @RequestBody CategorieUpdateDto request);
}
