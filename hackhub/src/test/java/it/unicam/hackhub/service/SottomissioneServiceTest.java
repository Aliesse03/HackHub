package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.repository.memoria.InMemoryHackathonRepository;
import it.unicam.hackhub.repository.memoria.InMemoryInvitoRepository;
import it.unicam.hackhub.repository.memoria.InMemoryStaffRepository;
import it.unicam.hackhub.repository.memoria.InMemoryTeamRepository;
import it.unicam.hackhub.repository.memoria.InMemoryUtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SottomissioneServiceTest {
    private final LocalDate oggi = LocalDate.now();
    private SottomissioneService service;
    private AggiornaStatoService tempo;
    private Utente paolo;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        StaffRepository staff = new InMemoryStaffRepository();
        MembroStaff organizzatore = staff.save(new MembroStaff("Anna", "Rossi", "anna@x.it", "pw"));
        MembroStaff giudice = staff.save(new MembroStaff("Marco", "Bianchi", "marco@x.it", "pw"));
        MembroStaff mentore = staff.save(new MembroStaff("Sara", "Verdi", "sara@x.it", "pw"));
        HackathonRepository hackathons = new InMemoryHackathonRepository();
        UtenteRepository utenti = new InMemoryUtenteRepository();
        paolo = utenti.save(new Utente("Paolo", "Neri", "paolo@x.it", "pw"));
        new TeamService(new InMemoryTeamRepository(), utenti, new InMemoryInvitoRepository()).creaTeam(paolo.getId(), "I Debugger");

        // scadenza iscrizioni tra 5 giorni, inizio tra 10, fine tra 12
        hackathon = new HackathonService(hackathons, staff).creaHackathon(organizzatore.getId(), new CreaHackathonRequest(
                "Hack1", "Regole", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12), "Camerino",
                new BigDecimal("500"), 4, giudice.getId(), List.of(mentore.getId())));
        new IscrizioneService(hackathons, utenti).iscriviTeam(paolo.getId(), hackathon.getId(), oggi);

        service = new SottomissioneService(hackathons, utenti);
        tempo = new AggiornaStatoService(hackathons);
    }

    @Test
    void invioRiuscito() {
        tempo.aggiornaTutti(oggi.plusDays(11)); // in corso
        service.inviaSottomissione(paolo.getId(), hackathon.getId(), "La nostra app", "https://github.com/debugger");
        assertEquals(1, hackathon.getSottomissioni().size());
        Sottomissione s = hackathon.getSottomissioni().get(0);
        assertEquals("La nostra app", s.getDescrizione());
        assertNotNull(s.getDataInvio());
        assertFalse(s.isValutata());
    }

    @Test
    void secondoInvioAggiorna() { // UC09
        tempo.aggiornaTutti(oggi.plusDays(11));
        service.inviaSottomissione(paolo.getId(), hackathon.getId(), "Versione 1", "https://link1");
        service.inviaSottomissione(paolo.getId(), hackathon.getId(), "Versione 2", "https://link2");
        assertEquals(1, hackathon.getSottomissioni().size());
        assertEquals("Versione 2", hackathon.getSottomissioni().get(0).getDescrizione());
        assertEquals("https://link2", hackathon.getSottomissioni().get(0).getLink());
    }

    @Test
    void invioConHackathonAncoraInIscrizione() {
        assertThrows(IllegalStateException.class,
                () -> service.inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link"));
    }

    @Test
    void invioDopoLaFine() { // sequenza alternativa 5a
        tempo.aggiornaTutti(oggi.plusDays(13)); // in valutazione
        assertThrows(IllegalStateException.class,
                () -> service.inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link"));
        assertTrue(hackathon.getSottomissioni().isEmpty());
    }
}
