package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

public class InValutazioneState extends AbstractHackathonState {

    @Override
    public String getNome() { return "in valutazione"; }

    @Override
    public StatoHackathon getTipo() { return StatoHackathon.IN_VALUTAZIONE; }

    @Override
    public void valuta(Hackathon h, Sottomissione s, MembroStaff giudice, String giudizio, int punteggio) {
        h.registraValutazione(s, giudice, giudizio, punteggio);
    }
    @Override
    public void proclamaVincitore(Hackathon h, Team vincitore) {
        h.registraVincitore(vincitore);
        h.setStato(new ConclusoState());
    }
}
