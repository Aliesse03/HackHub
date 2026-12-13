package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.pagamento.ServizioPagamento;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VincitoreServiceTest {
    private final LocalDate oggi = LocalDate.now();
    private VincitoreService service;
    private ValutazioneService valutazioneService;
    private MembroStaff organizzatore, giudice;
    private Hackathon hackathon;
    private Team debugger, senzaSottomissione;
    /** Pagamenti "finti": al posto dell'adapter vero, registriamo le chiamate. */
    private final List<String> pagamenti = new ArrayList<>();

    @BeforeEach
    void setUp() {
        StaffRepository staff = new InMemoryStaffRepository();
        organizzatore = staff.save(new MembroStaff("Anna", "Rossi", "anna@x.it", "pw"));
        giudice = staff.save(new MembroStaff("Marco", "Bianchi", "marco@x.it", "pw"));
        MembroStaff mentore = staff.save(new MembroStaff("Sara", "Verdi", "sara@x.it", "pw"));
        HackathonRepository hackathons = new InMemoryHackathonRepository();
        UtenteRepository utenti = new InMemoryUtenteRepository();
        TeamRepository teams = new InMemoryTeamRepository();
        TeamService teamService = new TeamService(teams, utenti, new InMemoryInvitoRepository());
        Utente paolo = utenti.save(new Utente("Paolo", "Neri", "paolo@x.it", "pw"));
        Utente giulia = utenti.save(new Utente("Giulia", "Blu", "giulia@x.it", "pw"));
        debugger = teamService.creaTeam(paolo.getId(), "I Debugger");
        senzaSottomissione = teamService.creaTeam(giulia.getId(), "I Ritardatari");

        hackathon = new HackathonService(hackathons, staff).creaHackathon(organizzatore.getId(), new CreaHackathonRequest(
                "Hack1", "Regole", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12), "Camerino",
                new BigDecimal("500"), 4, giudice.getId(), List.of(mentore.getId())));
        IscrizioneService iscrizioni = new IscrizioneService(hackathons, utenti);
        iscrizioni.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        iscrizioni.iscriviTeam(giulia.getId(), hackathon.getId(), oggi);
        AggiornaStatoService tempo = new AggiornaStatoService(hackathons);
        tempo.aggiornaTutti(oggi.plusDays(11)); // in corso
        new SottomissioneService(hackathons, utenti).inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link");
        tempo.aggiornaTutti(oggi.plusDays(13)); // in valutazione

        valutazioneService = new ValutazioneService(hackathons, staff);
        ServizioPagamento pagamentoFinto = (team, euro) -> pagamenti.add(team.getNome() + " " + euro);
        service = new VincitoreService(hackathons, teams, pagamentoFinto);
    }

    private void valutaTutto() {
        Long idSottomissione = hackathon.getSottomissioni().get(0).getId();
        valutazioneService.valuta(giudice.getId(), hackathon.getId(), idSottomissione, "Ottimo", 9);
    }

    @Test
    void proclamazioneRiuscita() {
        valutaTutto();
        service.proclamaVincitore(organizzatore.getId(), hackathon.getId(), debugger.getId());
        assertEquals(debugger, hackathon.getVincitore());
        assertEquals("concluso", hackathon.getStato().getNome());
        assertEquals(List.of("I Debugger 500"), pagamenti); // premio erogato tramite ServizioPagamento
    }

    @Test
    void proclamazioneConSottomissioniNonValutate() { // sequenza alternativa 2a
        assertThrows(IllegalStateException.class,
                () -> service.proclamaVincitore(organizzatore.getId(), hackathon.getId(), debugger.getId()));
        assertNull(hackathon.getVincitore());
        assertTrue(pagamenti.isEmpty());
    }

    @Test
    void teamSenzaSottomissione() { // sequenza alternativa 4a
        valutaTutto();
        assertThrows(IllegalArgumentException.class,
                () -> service.proclamaVincitore(organizzatore.getId(), hackathon.getId(), senzaSottomissione.getId()));
        assertEquals("in valutazione", hackathon.getStato().getNome());
        assertTrue(pagamenti.isEmpty());
    }
}
