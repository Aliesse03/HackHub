package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.StatoInvito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/** UC04 Crea team, UC05 Invita utente, UC06 Rispondi a invito. */
@Service
@Transactional
public class TeamService {
    private final TeamRepository teamRepository;
    private final UtenteRepository utenteRepository;
    private final InvitoRepository invitoRepository;
    private final HackathonRepository hackathonRepository;

    public TeamService(TeamRepository teamRepository, UtenteRepository utenteRepository,
                       InvitoRepository invitoRepository, HackathonRepository hackathonRepository) {
        this.teamRepository = teamRepository;
        this.utenteRepository = utenteRepository;
        this.invitoRepository = invitoRepository;
        this.hackathonRepository = hackathonRepository;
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

    /** UC06 passo 1 - gli inviti ricevuti dall'utente. */
    @Transactional(readOnly = true)
    public List<Invito> invitiRicevuti(Long idUtente) {
        return invitoRepository.findByInvitato(trovaUtente(idUtente));
    }

    /** UC06 - l'utente accetta (ed entra nel team) o rifiuta un invito. */
    public void rispondiInvito(Long idUtente, Long idInvito, boolean accetta) {
        Utente utente = trovaUtente(idUtente);
        Invito invito = invitoRepository.findById(idInvito)
                .orElseThrow(() -> new NoSuchElementException("Invito non trovato"));
        if (!invito.getInvitato().getId().equals(idUtente))
            throw new IllegalStateException("Questo invito non è indirizzato a te");
        if (!accetta) {
            invito.rifiuta();
            return;
        }
        if (utente.haTeam())                                                     // UC06 4.1a
            throw new IllegalStateException("Appartieni già a un team");
        Team team = invito.getTeam();
        // UC06 4.2a: il team non deve superare la dimensione massima degli hackathon a cui è iscritto
        for (Hackathon h : hackathonRepository.findByTeamIscrittiContaining(team)) {
            if (team.getNumeroMembri() + 1 > h.getDimensioneMaxTeam())
                throw new IllegalStateException("Il team ha già il numero massimo di membri per " + h.getNome());
        }
        invito.accetta();
        team.aggiungiMembro(utente);
        // UC06 passo 4.4: gli altri inviti ancora in attesa dell'utente vengono rifiutati
        for (Invito altro : invitoRepository.findByInvitato(utente)) {
            if (altro.isInAttesa()) altro.rifiuta();
        }
    }

    private Utente trovaUtente(Long id) {
        return utenteRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }
}