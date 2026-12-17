package it.unicam.hackhub.service;

import it.unicam.hackhub.repository.HackathonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** UC20 - il Tempo fa avanzare lo stato di tutti gli hackathon. */
@Service
@Transactional
public class AggiornaStatoService {
    private final HackathonRepository hackathonRepository;

    public AggiornaStatoService(HackathonRepository hackathonRepository) {
        this.hackathonRepository = hackathonRepository;
    }

    public void aggiornaTutti(LocalDate oggi) {
        hackathonRepository.findAll().forEach(h -> h.aggiornaStato(oggi));
    }
}