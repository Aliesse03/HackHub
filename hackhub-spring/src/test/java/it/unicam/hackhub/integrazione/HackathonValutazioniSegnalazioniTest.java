package it.unicam.hackhub.integrazione;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.StatoSegnalazione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.stato.StatoHackathon;
import it.unicam.hackhub.service.CreaHackathonRequest;
import it.unicam.hackhub.service.IscrizioneService;
import it.unicam.hackhub.service.SegnalazioneService;
import it.unicam.hackhub.service.SottomissioneService;
import it.unicam.hackhub.service.TeamService;
import it.unicam.hackhub.service.ValutazioneService;
import it.unicam.hackhub.service.VincitoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC12 Crea hackathon, UC01 Consulta, UC13 Aggiungi mentore, UC11 e UC19 Valutazioni,
 * UC14 Proclama vincitore, UC18 e UC15 Segnalazioni.
 */
class HackathonValutazioniSegnalazioniTest extends IntegrazioneBase {
    @Autowired TeamService teamService;
    @Autowired IscrizioneService iscrizioneService;
    @Autowired SottomissioneService sottomissioneService;
    @Autowired ValutazioneService valutazioneService;
    @Autowired VincitoreService vincitoreService;
    @Autowired SegnalazioneService segnalazioneService;

    private MembroStaff organizzatore, giudice, mentore, altroMentore;
    private Team team;   // il team di Paolo, creato dai metodi di preparazione qui sotto

    @BeforeEach
    void setUp() {
        organizzatore = staff("Anna", "anna@test.it");
        giudice = staff("Marco", "marco@test.it");
        mentore = staff("Sara", "sara@test.it");
        altroMentore = staff("Luigi", "luigi@test.it");   // non assegnato all'hackathon
    }

    // ---- UC12 Crea hackathon, UC01 Consulta hackathon

    @Test
    void creaHackathonValidoNasceInIscrizione() {
        Hackathon h = creaHackathon("Hack1", organizzatore, giudice, mentore);
        assertNotNull(h.getId());
        assertEquals(StatoHackathon.IN_ISCRIZIONE, h.getStato().getTipo());
        assertTrue(hackathonRepository.findById(h.getId()).isPresent());
        assertTrue(hackathonService.consultaHackathon().contains(h));
    }

    @Test
    void dateIncoerentiVengonoRifiutate() { // sequenza alternativa 7a
        var r = new CreaHackathonRequest("Hack2", "Regole", oggi.plusDays(10),
                oggi.plusDays(5), oggi.plusDays(12), "Camerino", BigDecimal.TEN, 4,
                giudice.getId(), List.of(mentore.getId()));
        assertThrows(IllegalArgumentException.class, () -> hackathonService.creaHackathon(organizzatore.getId(), r));
        assertFalse(hackathonRepository.existsByNome("Hack2"));
    }

    @Test
    void nomeDuplicatoVieneRifiutato() { // sequenza alternativa 7b
        creaHackathon("Hack3", organizzatore, giudice, mentore);
        assertThrows(IllegalStateException.class, () -> creaHackathon("Hack3", organizzatore, giudice, mentore));
    }

    // ---- UC13 Aggiungi mentore

    @Test
    void organizzatoreAggiungeUnMentore() {
        Hackathon h = creaHackathon("Hack1", organizzatore, giudice, mentore);
        hackathonService.aggiungiMentore(organizzatore.getId(), h.getId(), altroMentore.getId());
        assertTrue(h.getMentori().contains(altroMentore));
    }

    @Test
    void soloLOrganizzatoreAggiungeMentori() {
        Hackathon h = creaHackathon("Hack1", organizzatore, giudice, mentore);
        assertThrows(IllegalStateException.class,
                () -> hackathonService.aggiungiMentore(giudice.getId(), h.getId(), altroMentore.getId()));
    }

    @Test
    void ilGiudiceNonPuoEssereAncheMentore() {
        Hackathon h = creaHackathon("Hack1", organizzatore, giudice, mentore);
        assertThrows(IllegalArgumentException.class,
                () -> hackathonService.aggiungiMentore(organizzatore.getId(), h.getId(), giudice.getId()));
    }

    // ---- UC11 Visualizza sottomissioni, UC19 Valuta sottomissione, UC14 Proclama vincitore

    /** Hackathon con il team di Paolo iscritto, una sottomissione inviata e stato "in valutazione". */
    private Hackathon hackathonInValutazione() {
        Hackathon h = creaHackathon("Hack1", organizzatore, giudice, mentore);
        Utente paolo = utente("Paolo", "paolo@test.it");
        team = teamService.creaTeam(paolo.getId(), "I Debugger");
        iscrizioneService.iscriviTeam(paolo.getId(), h.getId(), oggi);
        portaInCorso();
        sottomissioneService.inviaSottomissione(paolo.getId(), h.getId(), "App", "https://github.com/debugger/app");
        portaInValutazione();
        return h;
    }

    @Test
    void valutazioneRiuscita() {
        Hackathon h = hackathonInValutazione();
        assertEquals(StatoHackathon.IN_VALUTAZIONE, h.getStato().getTipo());
        Sottomissione s = valutazioneService.visualizzaSottomissioni(giudice.getId(), h.getId()).get(0);

        valutazioneService.valuta(giudice.getId(), h.getId(), s.getId(), "Ottimo lavoro", 9);
        assertTrue(s.isValutata());
        assertEquals(9, s.getValutazione().getPunteggio());
        assertEquals(giudice, s.getValutazione().getGiudice());
        assertTrue(h.tutteValutate());
    }

    @Test
    void punteggioFuoriIntervallo() { // sequenza alternativa 6a
        Hackathon h = hackathonInValutazione();
        Sottomissione s = h.getSottomissioni().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> valutazioneService.valuta(giudice.getId(), h.getId(), s.getId(), "Bene", 11));
        assertFalse(s.isValutata());
    }

    @Test
    void soloIlGiudiceValuta() { // sequenza alternativa 1a
        Hackathon h = hackathonInValutazione();
        Sottomissione s = h.getSottomissioni().get(0);
        assertThrows(IllegalStateException.class,
                () -> valutazioneService.valuta(mentore.getId(), h.getId(), s.getId(), "Bene", 7));
        assertFalse(s.isValutata());
    }

    @Test
    void staffNonAssegnatoNonVedeLeSottomissioni() { // UC11
        Hackathon h = hackathonInValutazione();
        assertThrows(IllegalStateException.class,
                () -> valutazioneService.visualizzaSottomissioni(altroMentore.getId(), h.getId()));
    }

    @Test
    void vincitoreProclamatoEHackathonConcluso() {
        Hackathon h = hackathonInValutazione();
        Sottomissione s = h.getSottomissioni().get(0);
        valutazioneService.valuta(giudice.getId(), h.getId(), s.getId(), "Ottimo", 9);

        vincitoreService.proclamaVincitore(organizzatore.getId(), h.getId(), team.getId());
        assertEquals(team, h.getVincitore());
        assertEquals(StatoHackathon.CONCLUSO, h.getStato().getTipo());
    }

    @Test
    void nonSiProclamaSeMancanoValutazioni() {
        Hackathon h = hackathonInValutazione();
        assertThrows(IllegalStateException.class,
                () -> vincitoreService.proclamaVincitore(organizzatore.getId(), h.getId(), team.getId()));
        assertNull(h.getVincitore());
    }

    @Test
    void soloLOrganizzatoreProclamaIlVincitore() {
        Hackathon h = hackathonInValutazione();
        valutazioneService.valuta(giudice.getId(), h.getId(), h.getSottomissioni().get(0).getId(), "Ottimo", 9);
        assertThrows(IllegalStateException.class,
                () -> vincitoreService.proclamaVincitore(giudice.getId(), h.getId(), team.getId()));
        assertEquals(StatoHackathon.IN_VALUTAZIONE, h.getStato().getTipo());
    }

    // ---- UC18 Segnala team, UC15 Gestisci segnalazione

    /** Hackathon con il team di Paolo iscritto (ancora in iscrizione). */
    private Hackathon hackathonConTeam() {
        Hackathon h = creaHackathon("Hack1", organizzatore, giudice, mentore);
        Utente paolo = utente("Paolo", "paolo@test.it");
        team = teamService.creaTeam(paolo.getId(), "I Debugger");
        iscrizioneService.iscriviTeam(paolo.getId(), h.getId(), oggi);
        return h;
    }

    @Test
    void mentoreSegnalaUnTeamELOrganizzatoreLaVede() {
        Hackathon h = hackathonConTeam();
        Segnalazione s = segnalazioneService.segnala(mentore.getId(), h.getId(), team.getId(), "Codice copiato");
        assertTrue(s.isAperta());
        assertEquals(1, segnalazioneService.segnalazioni(organizzatore.getId(), h.getId()).size());
    }

    @Test
    void secondaSegnalazioneApertaSulloStessoTeamVieneRifiutata() { // UC18 3a
        Hackathon h = hackathonConTeam();
        segnalazioneService.segnala(mentore.getId(), h.getId(), team.getId(), "Codice copiato");
        assertThrows(IllegalStateException.class,
                () -> segnalazioneService.segnala(mentore.getId(), h.getId(), team.getId(), "Di nuovo"));
    }

    @Test
    void soloUnMentoreDellHackathonPuoSegnalare() {
        Hackathon h = hackathonConTeam();
        assertThrows(IllegalStateException.class,
                () -> segnalazioneService.segnala(altroMentore.getId(), h.getId(), team.getId(), "Codice copiato"));
    }

    @Test
    void squalificaTogliIlTeamDallHackathon() {
        Hackathon h = hackathonConTeam();
        Segnalazione s = segnalazioneService.segnala(mentore.getId(), h.getId(), team.getId(), "Codice copiato");

        segnalazioneService.decidi(organizzatore.getId(), s.getId(), true);
        assertEquals(StatoSegnalazione.TEAM_SQUALIFICATO, s.getStato());
        assertFalse(h.getTeamIscritti().contains(team));
    }

    @Test
    void archiviazioneLasciaIlTeamIscritto() {
        Hackathon h = hackathonConTeam();
        Segnalazione s = segnalazioneService.segnala(mentore.getId(), h.getId(), team.getId(), "Codice copiato");

        segnalazioneService.decidi(organizzatore.getId(), s.getId(), false);
        assertEquals(StatoSegnalazione.ARCHIVIATA, s.getStato());
        assertTrue(h.getTeamIscritti().contains(team));
    }

    @Test
    void soloLOrganizzatoreGestisceLeSegnalazioni() {
        Hackathon h = hackathonConTeam();
        Segnalazione s = segnalazioneService.segnala(mentore.getId(), h.getId(), team.getId(), "Codice copiato");
        assertThrows(IllegalStateException.class, () -> segnalazioneService.decidi(giudice.getId(), s.getId(), true));
        assertThrows(IllegalStateException.class, () -> segnalazioneService.segnalazioni(mentore.getId(), h.getId()));
        assertTrue(s.isAperta());
    }
}
