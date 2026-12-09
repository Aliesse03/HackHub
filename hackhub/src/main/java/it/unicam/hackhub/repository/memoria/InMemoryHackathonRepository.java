package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.repository.HackathonRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryHackathonRepository implements HackathonRepository {
    private final Map<Long, Hackathon> dati = new HashMap<>();
    private long prossimoId = 1;

    @Override
    public Hackathon save(Hackathon hackathon) {
        if (hackathon.getId() == null) hackathon.setId(prossimoId++);
        dati.put(hackathon.getId(), hackathon);
        return hackathon;
    }

    @Override
    public Optional<Hackathon> findById(Long id) { return Optional.ofNullable(dati.get(id)); }

    @Override
    public List<Hackathon> findAll() { return new ArrayList<>(dati.values()); }

    @Override
    public boolean existsByNome(String nome) {
        return dati.values().stream().anyMatch(h -> h.getNome().equalsIgnoreCase(nome));
    }
}
