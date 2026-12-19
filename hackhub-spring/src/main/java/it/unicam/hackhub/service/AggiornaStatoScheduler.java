package it.unicam.hackhub.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** L'attore "Tempo" (UC20): ogni notte Spring chiama da solo questo metodo. */
@Component
public class AggiornaStatoScheduler {
    private final AggiornaStatoService aggiornaStatoService;

    public AggiornaStatoScheduler(AggiornaStatoService aggiornaStatoService) {
        this.aggiornaStatoService = aggiornaStatoService;
    }

    @Scheduled(cron = "0 5 0 * * *")   // ogni giorno alle 00:05
    public void ogniGiorno() {
        aggiornaStatoService.aggiornaTutti(LocalDate.now());
    }
}