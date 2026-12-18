package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryUtenteRepository implements UtenteRepository {
    private final Map<Long, Utente> dati = new HashMap<>();
    private long prossimoId = 1;

    @Override
    public Utente save(Utente utente) {
        if (utente.getId() == null) utente.setId(prossimoId++);
        dati.put(utente.getId(), utente);
        return utente;
    }

    @Override
    public Optional<Utente> findById(Long id) { return Optional.ofNullable(dati.get(id)); }

    @Override
    public List<Utente> findAll() { return new ArrayList<>(dati.values()); }
}
