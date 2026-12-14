package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

import java.time.LocalDate;

public class InIscrizioneState extends AbstractHackathonState {

    @Override
    public String getNome() { return "in iscrizione"; }

    @Override
    public StatoHackathon getTipo() { return StatoHackathon.IN_ISCRIZIONE; }

    @Override
    public void iscriviTeam(Hackathon hackathon, Team team, LocalDate oggi) {
        if (oggi.isAfter(hackathon.getScadenzaIscrizioni()))
            throw new IllegalStateException("Le iscrizioni sono chiuse");
        hackathon.registraTeam(team);
    }

    @Override
    public void aggiorna(Hackathon hackathon, LocalDate oggi) {
        if (!oggi.isBefore(hackathon.getDataInizio()))
            hackathon.setStato(new InCorsoState());
    }
}