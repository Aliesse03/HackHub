package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.repository.HackathonRepository;

import java.time.LocalDate;

/** UC20 - Aggiorna stato hackathon: l'attore è il Tempo. */
public class AggiornaStatoService {
    private final HackathonRepository hackathonRepository;

    public AggiornaStatoService(HackathonRepository hackathonRepository) {
        this.hackathonRepository = hackathonRepository;
    }

    public void aggiornaTutti(LocalDate oggi) {
        for (Hackathon h : hackathonRepository.findAll()) {
            h.aggiornaStato(oggi);
            hackathonRepository.save(h);
        }
    }
}
