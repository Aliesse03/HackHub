package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.StatoInvito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

/** UC04 Crea team, UC05 Invita utente. */
@Service
@Transactional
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

    /** UC04 - l'utente crea un team e ne diventa il primo membro. */
    public Team creaTeam(Long idUtente, String nomeTeam) {
        Utente utente = trovaUtente(idUtente);
        if (utente.haTeam())
            throw new IllegalStateException("Appartieni già a un team");
        if (teamRepository.existsByNome(nomeTeam))
            throw new IllegalStateException("Esiste già un team con questo nome");
        return teamRepository.save(new Team(nomeTeam, utente));
    }

    /** UC05 - un membro del team invita un utente senza team. */
    public Invito invitaUtente(Long idMembro, Long idInvitato) {
        Utente membro = trovaUtente(idMembro);
        if (!membro.haTeam())
            throw new IllegalStateException("Devi appartenere a un team per invitare");
        Utente invitato = trovaUtente(idInvitato);
        Team team = membro.getTeam();
        if (invitoRepository.existsByTeamAndInvitatoAndStato(team, invitato, StatoInvito.IN_ATTESA))
            throw new IllegalStateException("C'è già un invito in attesa per questo utente");
        return invitoRepository.save(new Invito(team, invitato, LocalDateTime.now()));
    }

    private Utente trovaUtente(Long id) {
        return utenteRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }
}