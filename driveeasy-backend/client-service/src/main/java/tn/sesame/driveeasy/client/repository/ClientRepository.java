package tn.sesame.driveeasy.client.repository;

import org.springframework.stereotype.Repository;
import tn.sesame.driveeasy.client.model.Client;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class ClientRepository {
    private final Map<Long, Client> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public List<Client> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Client> findByCin(String cin) {
        if (cin == null) return Optional.empty();
        return store.values().stream()
                .filter(c -> c.getCin() != null && c.getCin().equalsIgnoreCase(cin.trim()))
                .findFirst();
    }

    public Optional<Client> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return store.values().stream()
                .filter(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public Optional<Client> findByNumeroPermis(String numeroPermis) {
        if (numeroPermis == null) return Optional.empty();
        return store.values().stream()
                .filter(c -> c.getNumeroPermis() != null && c.getNumeroPermis().equalsIgnoreCase(numeroPermis.trim()))
                .findFirst();
    }

    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(idSequence.getAndIncrement());
        }
        store.put(client.getId(), client);
        return client;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public List<Client> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim().toLowerCase();
        return store.values().stream()
                .filter(c -> (c.getNom() != null && c.getNom().toLowerCase().contains(q))
                        || (c.getPrenom() != null && c.getPrenom().toLowerCase().contains(q))
                        || (c.getCin() != null && c.getCin().toLowerCase().contains(q))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(q)))
                .collect(Collectors.toList());
    }
}
