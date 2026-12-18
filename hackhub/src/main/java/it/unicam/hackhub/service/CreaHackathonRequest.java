package it.unicam.hackhub.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** I dati che l'Organizzatore inserisce al passo 3 e 5 di UC12. */
public record CreaHackathonRequest(
        String nome,
        String regolamento,
        LocalDate scadenzaIscrizioni,
        LocalDate dataInizio,
        LocalDate dataFine,
        String luogo,
        BigDecimal premio,
        int dimensioneMaxTeam,
        Long idGiudice,
        List<Long> idMentori) {
}
