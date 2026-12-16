package it.unicam.hackhub.esterni;

import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.calendar.PrenotazioneCall;
import it.unicam.hackhub.model.calendar.ServizioCalendar;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Adapter: traduce le nostre chiamate (ServizioCalendar) in quelle del calendario esterno. */
@Component
public class CalendarAdapter implements ServizioCalendar {

    private final CalendarEsterno esterno;

    public CalendarAdapter(CalendarEsterno esterno) {
        this.esterno = esterno;
    }

    @Override
    public PrenotazioneCall prenotaCall(MembroStaff mentore, Team team, LocalDateTime inizio, int durataMinuti) {
        List<String> partecipanti = new ArrayList<>();
        partecipanti.add(mentore.getEmail());
        team.getMembri().forEach(u -> partecipanti.add(u.getEmail()));
        Map<String, String> evento = esterno.createEvent(
                "Supporto HackHub - team " + team.getNome(), inizio.toString(), durataMinuti, partecipanti);
        if (evento == null || evento.get("meetingUrl") == null)   // UC17 alternativa 7a
            throw new IllegalStateException("Il Calendar non ha lo slot disponibile: scegli un altro orario");
        return new PrenotazioneCall(evento.get("eventId"), evento.get("meetingUrl"));
    }
}
