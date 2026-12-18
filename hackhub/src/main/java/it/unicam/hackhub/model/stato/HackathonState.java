package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

import java.time.LocalDate;

public interface HackathonState {
    String getNome();
    void iscriviTeam(Hackathon hackathon, Team team, LocalDate oggi);
    void aggiorna(Hackathon hackathon, LocalDate oggi);
}