package it.unicam.hackhub.esterni;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Adaptee: simula il servizio di calendario esterno, con la sua firma "scomoda" (date in testo, mappe). */
@Component
public class CalendarEsterno {

    public Map<String, String> createEvent(String title, String startIso, int minutes, List<String> attendees) {
        String id = "EVT-" + System.nanoTime();
        return Map.of("eventId", id, "meetingUrl", "https://meet.example.com/" + id);
    }
}
