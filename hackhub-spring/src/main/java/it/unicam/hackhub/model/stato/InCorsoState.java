package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class InCorsoState extends AbstractHackathonState {

    @Override
    public String getNome() { return "in corso"; }

    @Override
    public StatoHackathon getTipo() { return StatoHackathon.IN_CORSO; }

    @Override
    public void inviaSottomissione(Hackathon h, Team t, String descrizione, String link, LocalDateTime adesso) {
        h.registraSottomissione(t, descrizione, link, adesso);
    }

    @Override
    public void aggiorna(Hackathon hackathon, LocalDate oggi) {
        if (oggi.isAfter(hackathon.getDataFine()))
            hackathon.setStato(new InValutazioneState());
    }
}
