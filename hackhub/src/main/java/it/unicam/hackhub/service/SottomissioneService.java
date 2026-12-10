package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.UtenteRepository;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

public class SottomissioneService {
    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;

    public SottomissioneService(HackathonRepository h, UtenteRepository u) {
        this.hackathonRepository = h;
        this.utenteRepository = u;
    }

    /** UC08 - Invia sottomissione (e UC09 - Aggiorna, se esiste già) */
    public void inviaSottomissione(Long idMembro, Long idHackathon, String descrizione, String link) {
        Utente membro = utenteRepository.findById(idMembro)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        if (!membro.haTeam())
            throw new IllegalStateException("Non appartieni a nessun team");
        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
        hackathon.inviaSottomissione(membro.getTeam(), descrizione, link, LocalDateTime.now());
        hackathonRepository.save(hackathon);
    }
}
