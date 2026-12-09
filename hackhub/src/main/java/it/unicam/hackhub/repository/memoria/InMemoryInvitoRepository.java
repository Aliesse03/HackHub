package it.unicam.hackhub.repository.memoria;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.InvitoRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryInvitoRepository implements InvitoRepository {
    private final Map<Long, Invito> dati = new HashMap<>();
    private long prossimoId = 1;

    @Override
    public Invito save(Invito invito) {
        if (invito.getId() == null) invito.setId(prossimoId++);
        dati.put(invito.getId(), invito);
        return invito;
    }

    @Override
    public Optional<Invito> findById(Long id) { return Optional.ofNullable(dati.get(id)); }

    @Override
    public List<Invito> findByInvitato(Utente invitato) {
        return dati.values().stream().filter(i -> i.getInvitato().equals(invitato)).toList();
    }

    @Override
    public boolean existsInAttesa(Team team, Utente invitato) {
        return dati.values().stream().anyMatch(i ->
                i.getTeam().equals(team) && i.getInvitato().equals(invitato) && i.isInAttesa());
    }
}
