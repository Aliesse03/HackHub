package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.repository.TeamRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTeamRepository implements TeamRepository {
    private final Map<Long, Team> dati = new HashMap<>();
    private long prossimoId = 1;

    @Override
    public Team save(Team team) {
        if (team.getId() == null) team.setId(prossimoId++);
        dati.put(team.getId(), team);
        return team;
    }

    @Override
    public Optional<Team> findById(Long id) { return Optional.ofNullable(dati.get(id)); }

    @Override
    public List<Team> findAll() { return new ArrayList<>(dati.values()); }

    @Override
    public boolean existsByNome(String nome) {
        return dati.values().stream().anyMatch(t -> t.getNome().equalsIgnoreCase(nome));
    }
}
