package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Sottomissione;

public class InValutazioneState extends AbstractHackathonState {

    @Override
    public String getNome() { return "in valutazione"; }

    @Override
    public void valuta(Hackathon h, Sottomissione s, MembroStaff giudice, String giudizio, int punteggio) {
        h.registraValutazione(s, giudice, giudizio, punteggio);
    }
}
