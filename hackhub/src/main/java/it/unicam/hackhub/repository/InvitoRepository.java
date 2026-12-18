package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.util.List;
import java.util.Optional;

public interface InvitoRepository {
    Invito save(Invito invito);
    Optional<Invito> findById(Long id);
    List<Invito> findByInvitato(Utente invitato);
    boolean existsInAttesa(Team team, Utente invitato);
}
