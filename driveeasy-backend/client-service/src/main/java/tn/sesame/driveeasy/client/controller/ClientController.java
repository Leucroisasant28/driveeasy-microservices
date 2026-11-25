package tn.sesame.driveeasy.client.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.sesame.driveeasy.client.dto.CategorieUpdateRequest;
import tn.sesame.driveeasy.client.dto.ClientRequest;
import tn.sesame.driveeasy.client.dto.EligibiliteResponse;
import tn.sesame.driveeasy.client.model.Client;
import tn.sesame.driveeasy.client.service.ClientService;

import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public ResponseEntity<List<Client>> getClients(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(clientService.getClients(q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getClientById(id));
    }

    @PostMapping
    public ResponseEntity<Client> createClient(@Valid @RequestBody ClientRequest request) {
        Client created = clientService.createClient(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return ResponseEntity.ok(clientService.updateClient(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/eligibilite")
    public ResponseEntity<EligibiliteResponse> checkEligibilite(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.checkEligibilite(id));
    }

    @PatchMapping("/{id}/categorie")
    public ResponseEntity<Client> updateCategorie(@PathVariable Long id, @Valid @RequestBody CategorieUpdateRequest request) {
        return ResponseEntity.ok(clientService.updateCategorie(id, request));
    }
}
