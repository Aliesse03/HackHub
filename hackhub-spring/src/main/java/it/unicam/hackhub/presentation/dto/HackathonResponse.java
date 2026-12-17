package it.unicam.hackhub.presentation.dto;

import it.unicam.hackhub.model.Hackathon;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Quello che si mostra di un hackathon: niente entità nel JSON. */
public record HackathonResponse(Long id, String nome, String regolamento, LocalDate scadenzaIscrizioni,
                                LocalDate dataInizio, LocalDate dataFine, String luogo, BigDecimal premio,
                                int dimensioneMaxTeam, String stato) {
    public static HackathonResponse da(Hackathon h) {
        return new HackathonResponse(h.getId(), h.getNome(), h.getRegolamento(), h.getScadenzaIscrizioni(),
                h.getDataInizio(), h.getDataFine(), h.getLuogo(), h.getPremio(), h.getDimensioneMaxTeam(),
                h.getStato().getNome());
    }
}