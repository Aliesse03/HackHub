package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.UtenteRepository;

import java.time.LocalDate;
import java.util.NoSuchElementException;

public class IscrizioneService {
    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;

    public IscrizioneService(HackathonRepository hackathonRepository, UtenteRepository utenteRepository) {
        this.hackathonRepository = hackathonRepository;
        this.utenteRepository = utenteRepository;
    }

    /** UC07 - Iscrivi team a hackathon */
    public void iscriviTeam(Long idMembro, Long idHackathon, LocalDate oggi) {
        Utente membro = utenteRepository.findById(idMembro)
                .orElseThrow(() -> new NoSuchElementException("Utente " + idMembro + " non trovato"));
        if (!membro.haTeam())
            throw new IllegalStateException("Non appartieni a nessun team");

        Hackathon hackathon = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new NoSuchElementException("Hackathon " + idHackathon + " non trovato"));

        hackathon.iscriviTeam(membro.getTeam(), oggi); // i controlli li fa lo stato corrente
        hackathonRepository.save(hackathon);
    }
}
