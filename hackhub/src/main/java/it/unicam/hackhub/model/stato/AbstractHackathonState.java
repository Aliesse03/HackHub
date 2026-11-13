package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

import java.time.LocalDate;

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

    protected IllegalStateException nonPermesso(String operazione) {
        return new IllegalStateException(
                "Non è possibile " + operazione + ": l'hackathon è " + getNome());
    }
}