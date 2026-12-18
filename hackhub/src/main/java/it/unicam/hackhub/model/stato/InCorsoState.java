package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;

import java.time.LocalDate;

public class InCorsoState extends AbstractHackathonState {

    @Override
    public String getNome() { return "in corso"; }

    @Override
    public void aggiorna(Hackathon hackathon, LocalDate oggi) {
        if (oggi.isAfter(hackathon.getDataFine()))
            hackathon.setStato(new InValutazioneState());
    }
}