package it.unicam.hackhub.model.stato;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface HackathonState {
    String getNome();
    StatoHackathon getTipo(); // per salvare lo stato nel database (iterazione 3)
    void iscriviTeam(Hackathon hackathon, Team team, LocalDate oggi);
    void aggiorna(Hackathon hackathon, LocalDate oggi);
    // aggiunti nell'iterazione 2
    void inviaSottomissione(Hackathon hackathon, Team team, String descrizione, String link, LocalDateTime adesso);
    void valuta(Hackathon hackathon, Sottomissione s, MembroStaff giudice, String giudizio, int punteggio);
    void proclamaVincitore(Hackathon hackathon, Team vincitore);
}
