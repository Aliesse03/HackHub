package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Di default ogni operazione è vietata: ogni stato abilita solo le sue. */
public abstract class AbstractHackathonState implements HackathonState {

    @Override
    public void iscriviTeam(Hackathon hackathon, Team team, LocalDate oggi) {
        throw nonPermesso("iscrivere un team");
    }

    @Override
    public void aggiorna(Hackathon hackathon, LocalDate oggi) {
        // di default lo stato non cambia
    }

    @Override
    public void inviaSottomissione(Hackathon h, Team t, String descrizione, String link, LocalDateTime adesso) {
        throw nonPermesso("inviare o modificare una sottomissione");
    }

    @Override
    public void valuta(Hackathon h, Sottomissione s, MembroStaff giudice, String giudizio, int punteggio) {
        throw nonPermesso("valutare");
    }

    @Override
    public void proclamaVincitore(Hackathon h, Team vincitore) {
        throw nonPermesso("proclamare il vincitore");
    }

    protected IllegalStateException nonPermesso(String operazione) {
        return new IllegalStateException(
                "Non è possibile " + operazione + ": l'hackathon è " + getNome());
    }
}
