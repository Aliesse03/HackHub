package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.NoSuchElementException;

/** UC07 Iscrivi team a hackathon. */
@Service
@Transactional
public class IscrizioneService {
    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;

    public IscrizioneService(HackathonRepository hackathonRepository, UtenteRepository utenteRepository) {
        this.hackathonRepository = hackathonRepository;
        this.utenteRepository = utenteRepository;
    }

    public void iscriviTeam(Long idMembro, Long idHackathon, LocalDate oggi) {
        Utente membro = utenteRepository.findById(idMembro)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        if (!membro.haTeam())
            throw new IllegalStateException("Devi appartenere a un team per iscriverlo");
        Hackathon h = hackathonRepository.findById(idHackathon)
                .orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
        h.iscriviTeam(membro.getTeam(), oggi);              // il pattern State decide se è permesso
    }
}