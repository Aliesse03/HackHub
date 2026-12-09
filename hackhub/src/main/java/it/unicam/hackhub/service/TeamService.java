package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

public class TeamService {
    private final TeamRepository teamRepository;
    private final UtenteRepository utenteRepository;
    private final InvitoRepository invitoRepository;

    public TeamService(TeamRepository teamRepository, UtenteRepository utenteRepository,
                       InvitoRepository invitoRepository) {
        this.teamRepository = teamRepository;
        this.utenteRepository = utenteRepository;
        this.invitoRepository = invitoRepository;
    }

    /** UC04 - Crea team */
    public Team creaTeam(Long idUtente, String nomeTeam) {
        Utente fondatore = trovaUtente(idUtente);
        if (fondatore.haTeam())
            throw new IllegalStateException("Appartieni già a un team");
        if (teamRepository.existsByNome(nomeTeam))
            throw new IllegalArgumentException("Il nome " + nomeTeam + " è già usato");
        Team team = new Team(nomeTeam, fondatore);
        return teamRepository.save(team);
    }

    /** UC05 - Invita utente nel team (incluso in UC04) */
    public Invito invitaUtente(Long idMembro, Long idInvitato) {
        Utente membro = trovaUtente(idMembro);
        if (!membro.haTeam())
            throw new IllegalStateException("Devi appartenere a un team per invitare");
        Utente invitato = trovaUtente(idInvitato);
        if (invitoRepository.existsInAttesa(membro.getTeam(), invitato))
            throw new IllegalStateException("Esiste già un invito in attesa per " + invitato.getEmail());
        Invito invito = new Invito(membro.getTeam(), invitato, LocalDateTime.now());
        return invitoRepository.save(invito);
    }

    private Utente trovaUtente(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Utente " + id + " non trovato"));
    }
}
