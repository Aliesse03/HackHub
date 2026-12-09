package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.TeamRepository;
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

class IscrizioneServiceTest {
    private final LocalDate oggi = LocalDate.now();
    private HackathonService hackathonService;
    private IscrizioneService service;
    private UtenteRepository utenti;
    private TeamRepository teams;
    private MembroStaff organizzatore, giudice, mentore;
    private Utente paolo;
    private Team team;

    @BeforeEach
    void setUp() {
        StaffRepository staff = new InMemoryStaffRepository();
        organizzatore = staff.save(new MembroStaff("Anna", "Rossi", "anna@x.it", "pw"));
        giudice = staff.save(new MembroStaff("Marco", "Bianchi", "marco@x.it", "pw"));
        mentore = staff.save(new MembroStaff("Sara", "Verdi", "sara@x.it", "pw"));
        HackathonRepository hackathons = new InMemoryHackathonRepository();
        hackathonService = new HackathonService(hackathons, staff);

        utenti = new InMemoryUtenteRepository();
        teams = new InMemoryTeamRepository();
        paolo = utenti.save(new Utente("Paolo", "Neri", "paolo@x.it", "pw"));
        team = new TeamService(teams, utenti, new InMemoryInvitoRepository()).creaTeam(paolo.getId(), "I Debugger");

        service = new IscrizioneService(hackathons, utenti);
    }

    /** Hackathon con scadenza tra 5 giorni, inizio tra 10, fine tra 12. */
    private Hackathon creaHackathon(String nome, int dimensioneMaxTeam) {
        return hackathonService.creaHackathon(organizzatore.getId(), new CreaHackathonRequest(
                nome, "Regole", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12), "Camerino",
                new BigDecimal("500"), dimensioneMaxTeam, giudice.getId(), List.of(mentore.getId())));
    }

    @Test
    void iscrizioneRiuscita() {
        Hackathon h = creaHackathon("Hack1", 4);
        service.iscriviTeam(paolo.getId(), h.getId(), oggi);
        assertTrue(h.getTeamIscritti().contains(team));
    }

    @Test
    void iscrizioneDopoLaScadenzaRifiutata() { // sequenza alternativa 4a
        Hackathon h = creaHackathon("Hack2", 4);
        assertThrows(IllegalStateException.class,
                () -> service.iscriviTeam(paolo.getId(), h.getId(), oggi.plusDays(6)));
    }

    @Test
    void teamTroppoGrandeRifiutato() { // sequenza alternativa 5a
        Hackathon h = creaHackathon("Hack3", 1);
        team.aggiungiMembro(utenti.save(new Utente("Giulia", "Blu", "giulia@x.it", "pw")));
        assertThrows(IllegalStateException.class, () -> service.iscriviTeam(paolo.getId(), h.getId(), oggi));
    }

    @Test
    void teamGiaIscrittoRifiutato() { // sequenza alternativa 6a
        Hackathon h = creaHackathon("Hack4", 4);
        service.iscriviTeam(paolo.getId(), h.getId(), oggi);
        assertThrows(IllegalStateException.class, () -> service.iscriviTeam(paolo.getId(), h.getId(), oggi));
    }

    @Test
    void iscrizioneConHackathonInCorsoRifiutata() {
        Hackathon h = creaHackathon("Hack5", 4);
        h.aggiornaStato(h.getDataInizio());
        assertEquals("in corso", h.getStato().getNome());
        assertThrows(IllegalStateException.class, () -> service.iscriviTeam(paolo.getId(), h.getId(), oggi));
    }
}
