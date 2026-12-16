package it.unicam.hackhub.presentation.dto;

import it.unicam.hackhub.model.RichiestaSupporto;

import java.time.LocalDateTime;

/** Quello che si mostra di una richiesta di supporto (niente entità nel JSON). */
public record RichiestaSupportoResponse(Long id, String team, String descrizione, LocalDateTime data,
                                        String stato, String mentore, LocalDateTime dataCall, String linkCall) {

    public static RichiestaSupportoResponse da(RichiestaSupporto r) {
        return new RichiestaSupportoResponse(r.getId(), r.getTeam().getNome(), r.getDescrizione(), r.getData(),
                r.getStato().name(), r.getMentore() == null ? null : r.getMentore().getEmail(),
                r.getDataCall(), r.getLinkCall());
    }
}
