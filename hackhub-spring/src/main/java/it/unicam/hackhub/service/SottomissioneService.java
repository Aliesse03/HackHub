package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

/** UC08 Invia sottomissione e UC09 Aggiorna sottomissione. */
@Service
@Transactional
public class SottomissioneService {
    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;

    public SottomissioneService(HackathonRepository h, UtenteRepository u) {
        this.hackathonRepository = h;
        this.utenteRepository = u;
    }

    public void inviaSottomissione(Long idMembro, Long idHackathon, String descrizione, String link) {
        Utente membro = utenteRepository.findById(idMembro)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        if (!membro.haTeam())
            throw new IllegalStateException("Devi appartenere a un team per inviare una sottomissione");
        Hackathon h = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
        h.inviaSottomissione(membro.getTeam(), descrizione, link, LocalDateTime.now());
    }
}