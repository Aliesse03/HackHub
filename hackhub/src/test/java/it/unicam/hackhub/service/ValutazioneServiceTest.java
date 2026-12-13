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

class ValutazioneServiceTest {
    private final LocalDate oggi = LocalDate.now();
    private ValutazioneService service;
    private MembroStaff giudice, mentore, estraneo;
    private Hackathon hackathon;
    private Sottomissione sottomissione;

    @BeforeEach
    void setUp() {
        StaffRepository staff = new InMemoryStaffRepository();
        MembroStaff organizzatore = staff.save(new MembroStaff("Anna", "Rossi", "anna@x.it", "pw"));
        giudice = staff.save(new MembroStaff("Marco", "Bianchi", "marco@x.it", "pw"));
        mentore = staff.save(new MembroStaff("Sara", "Verdi", "sara@x.it", "pw"));
        estraneo = staff.save(new MembroStaff("Luigi", "Gialli", "luigi@x.it", "pw")); // non assegnato
        HackathonRepository hackathons = new InMemoryHackathonRepository();
        UtenteRepository utenti = new InMemoryUtenteRepository();
        Utente paolo = utenti.save(new Utente("Paolo", "Neri", "paolo@x.it", "pw"));
        new TeamService(new InMemoryTeamRepository(), utenti, new InMemoryInvitoRepository()).creaTeam(paolo.getId(), "I Debugger");

        hackathon = new HackathonService(hackathons, staff).creaHackathon(organizzatore.getId(), new CreaHackathonRequest(
                "Hack1", "Regole", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12), "Camerino",
                new BigDecimal("500"), 4, giudice.getId(), List.of(mentore.getId())));
        new IscrizioneService(hackathons, utenti).iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        AggiornaStatoService tempo = new AggiornaStatoService(hackathons);
        tempo.aggiornaTutti(oggi.plusDays(11)); // in corso
        new SottomissioneService(hackathons, utenti).inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link");
        tempo.aggiornaTutti(oggi.plusDays(13)); // in valutazione
        sottomissione = hackathon.getSottomissioni().get(0);

        service = new ValutazioneService(hackathons, staff);
    }

    @Test
    void valutazioneRiuscita() {
        assertEquals(1, service.visualizzaSottomissioni(giudice.getId(), hackathon.getId()).size());
        service.valuta(giudice.getId(), hackathon.getId(), sottomissione.getId(), "Ottimo lavoro", 9);
        assertTrue(sottomissione.isValutata());
        assertEquals(9, sottomissione.getValutazione().getPunteggio());
        assertEquals(giudice, sottomissione.getValutazione().getGiudice());
        assertTrue(hackathon.tutteValutate());
    }

    @Test
    void punteggioFuoriIntervallo() { // sequenza alternativa 6a
        assertThrows(IllegalArgumentException.class,
                () -> service.valuta(giudice.getId(), hackathon.getId(), sottomissione.getId(), "Bene", 11));
        assertFalse(sottomissione.isValutata());
    }

    @Test
    void valutazioneDaChiNonEIlGiudice() { // sequenza alternativa 1a
        assertThrows(IllegalStateException.class,
                () -> service.valuta(mentore.getId(), hackathon.getId(), sottomissione.getId(), "Bene", 7));
        assertFalse(sottomissione.isValutata());
    }

    @Test
    void staffNonAssegnatoNonVedeLeSottomissioni() { // UC11
        assertThrows(IllegalStateException.class,
                () -> service.visualizzaSottomissioni(estraneo.getId(), hackathon.getId()));
    }
}
