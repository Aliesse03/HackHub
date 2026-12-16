package it.unicam.hackhub.model.calendar;

import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Team;

import java.time.LocalDateTime;

/** Target del pattern Adapter: l'interfaccia del calendario che serve a noi (UC17). */
public interface ServizioCalendar {
    PrenotazioneCall prenotaCall(MembroStaff mentore, Team team, LocalDateTime inizio, int durataMinuti);
}
