package it.unicam.hackhub.integrazione;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.StatoRichiesta;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.stato.StatoHackathon;
import it.unicam.hackhub.service.IscrizioneService;
import it.unicam.hackhub.service.SottomissioneService;
import it.unicam.hackhub.service.SupportoService;
import it.unicam.hackhub.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC07 Iscrivi team, UC20 Tempo, UC08 e UC09 Sottomissioni,
 * UC10 Richiedi supporto, UC16 Visualizza richieste, UC17 Gestisci richiesta (Adapter Calendar).
 */
class IscrizioniSottomissioniSupportoTest extends IntegrazioneBase {
    @Autowired TeamService teamService;
    @Autowired IscrizioneService iscrizioneService;
    @Autowired SottomissioneService sottomissioneService;
    @Autowired SupportoService supportoService;

    private MembroStaff mentore, altroMentore;
    private Hackathon hackathon;
    private Utente paolo;
    private Team team;

    @BeforeEach
    void setUp() {
        MembroStaff organizzatore = staff("Anna", "anna@test.it");
        MembroStaff giudice = staff("Marco", "marco@test.it");
        mentore = staff("Sara", "sara@test.it");
        altroMentore = staff("Luigi", "luigi@test.it");   // non assegnato all'hackathon
        hackathon = creaHackathon("Hack1", organizzatore, giudice, mentore);
        paolo = utente("Paolo", "paolo@test.it");
        team = teamService.creaTeam(paolo.getId(), "I Debugger");
    }

    // ---- UC07 Iscrivi team a hackathon

    @Test
    void iscrizioneRiuscita() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        Hackathon letto = hackathonRepository.findById(hackathon.getId()).orElseThrow();
        assertTrue(letto.getTeamIscritti().contains(team));
        assertEquals(1, hackathonRepository.findByTeamIscrittiContaining(team).size());
    }

    @Test
    void chiNonHaUnTeamNonPuoIscriversi() {
        Utente giada = utente("Giada", "giada@test.it");
        assertThrows(IllegalStateException.class,
                () -> iscrizioneService.iscriviTeam(giada.getId(), hackathon.getId(), oggi));
    }

    @Test
    void iscrizioneDopoLaScadenzaVieneRifiutata() { // sequenza alternativa: iscrizioni chiuse
        assertThrows(IllegalStateException.class,
                () -> iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi.plusDays(6)));
        assertTrue(hackathon.getTeamIscritti().isEmpty());
    }

    @Test
    void ilTeamNonSiIscriveDueVolte() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        assertThrows(IllegalStateException.class,
                () -> iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi));
        assertEquals(1, hackathon.getTeamIscritti().size());
    }

    @Test
    void conLHackathonInCorsoLeIscrizioniSonoChiuse() {
        portaInCorso();
        assertThrows(IllegalStateException.class,
                () -> iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi));
    }

    // ---- UC20 Tempo

    @Test
    void ilTempoFaAvanzareLoStato() {
        assertEquals(StatoHackathon.IN_ISCRIZIONE, hackathon.getStato().getTipo());
        portaInCorso();
        assertEquals(StatoHackathon.IN_CORSO, hackathon.getStato().getTipo());
        portaInValutazione();
        assertEquals(StatoHackathon.IN_VALUTAZIONE, hackathon.getStato().getTipo());
        // lo stato salvato nel database è quello giusto
        assertEquals(StatoHackathon.IN_VALUTAZIONE,
                hackathonRepository.findById(hackathon.getId()).orElseThrow().getStato().getTipo());
    }

    // ---- UC08 Invia sottomissione, UC09 Aggiorna sottomissione

    @Test
    void sottomissioneInviataEPoiAggiornata() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        portaInCorso();
        sottomissioneService.inviaSottomissione(paolo.getId(), hackathon.getId(), "Prima versione", "https://link/1");
        sottomissioneService.inviaSottomissione(paolo.getId(), hackathon.getId(), "Versione finale", "https://link/2");

        assertEquals(1, hackathon.getSottomissioni().size());            // UC09: la stessa, aggiornata
        Sottomissione s = hackathon.getSottomissioni().get(0);
        assertEquals("Versione finale", s.getDescrizione());
        assertEquals("https://link/2", s.getLink());
        assertEquals(team, s.getTeam());
    }

    @Test
    void sottomissionePrimaDellInizioVieneRifiutata() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        assertThrows(IllegalStateException.class,
                () -> sottomissioneService.inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link"));
    }

    @Test
    void sottomissioneDiUnTeamNonIscrittoVieneRifiutata() {
        portaInCorso();
        assertThrows(IllegalStateException.class,
                () -> sottomissioneService.inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link"));
        assertTrue(hackathon.getSottomissioni().isEmpty());
    }

    @Test
    void sottomissioneDopoLaFineVieneRifiutata() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        portaInValutazione();
        assertThrows(IllegalStateException.class,
                () -> sottomissioneService.inviaSottomissione(paolo.getId(), hackathon.getId(), "App", "https://link"));
    }

    // ---- UC10 Richiedi supporto, UC16 Visualizza richieste, UC17 Gestisci richiesta

    /** Il team di Paolo è iscritto e l'hackathon è in corso: si può chiedere supporto. */
    private RichiestaSupporto richiestaAperta() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);
        portaInCorso();
        return supportoService.richiediSupporto(paolo.getId(), hackathon.getId(), "Non parte il database");
    }

    @Test
    void richiestaDiSupportoVistaDalMentore() {
        RichiestaSupporto r = richiestaAperta();
        assertNotNull(r.getId());
        assertTrue(r.isAperta());
        assertEquals(team, r.getTeam());
        assertEquals(1, supportoService.richiesteAperte(mentore.getId(), hackathon.getId()).size());
    }

    @Test
    void supportoSoloDuranteLHackathon() {
        iscrizioneService.iscriviTeam(paolo.getId(), hackathon.getId(), oggi);   // ancora in iscrizione
        assertThrows(IllegalStateException.class,
                () -> supportoService.richiediSupporto(paolo.getId(), hackathon.getId(), "Aiuto"));
    }

    @Test
    void supportoSoloPerITeamIscritti() {
        portaInCorso();
        assertThrows(IllegalStateException.class,
                () -> supportoService.richiediSupporto(paolo.getId(), hackathon.getId(), "Aiuto"));
    }

    @Test
    void unMentoreDiUnAltroHackathonNonVedeLeRichieste() {
        richiestaAperta();
        assertThrows(IllegalStateException.class,
                () -> supportoService.richiesteAperte(altroMentore.getId(), hackathon.getId()));
    }

    @Test
    void callPrenotataTramiteLAdapterCalendar() { // UC17
        RichiestaSupporto r = richiestaAperta();
        LocalDateTime inizio = LocalDateTime.now().plusHours(2);

        RichiestaSupporto conCall = supportoService.proponiCall(mentore.getId(), r.getId(), inizio, 30);
        assertEquals(StatoRichiesta.CALL_PROPOSTA, conCall.getStato());
        assertEquals(mentore, conCall.getMentore());
        assertEquals(inizio, conCall.getDataCall());
        assertTrue(conCall.getLinkCall().startsWith("https://meet.example.com/"));   // link dato dal Calendar
        assertTrue(supportoService.richiesteAperte(mentore.getId(), hackathon.getId()).isEmpty());
    }

    @Test
    void callNelPassatoVieneRifiutata() { // UC17 5a
        RichiestaSupporto r = richiestaAperta();
        assertThrows(IllegalArgumentException.class,
                () -> supportoService.proponiCall(mentore.getId(), r.getId(), LocalDateTime.now().minusHours(1), 30));
        assertTrue(r.isAperta());
    }

    @Test
    void callDopoLaFineDellHackathonVieneRifiutata() { // UC17 5a
        RichiestaSupporto r = richiestaAperta();
        LocalDateTime dopoLaFine = hackathon.getDataFine().plusDays(1).atTime(10, 0);
        assertThrows(IllegalArgumentException.class,
                () -> supportoService.proponiCall(mentore.getId(), r.getId(), dopoLaFine, 30));
    }

    @Test
    void unaRichiestaHaUnaSolaCall() {
        RichiestaSupporto r = richiestaAperta();
        supportoService.proponiCall(mentore.getId(), r.getId(), LocalDateTime.now().plusHours(2), 30);
        assertThrows(IllegalStateException.class,
                () -> supportoService.proponiCall(mentore.getId(), r.getId(), LocalDateTime.now().plusHours(3), 30));
    }

    @Test
    void soloUnMentoreDellHackathonProponeLaCall() {
        RichiestaSupporto r = richiestaAperta();
        assertThrows(IllegalStateException.class,
                () -> supportoService.proponiCall(altroMentore.getId(), r.getId(), LocalDateTime.now().plusHours(2), 30));
        assertTrue(r.isAperta());
    }
}
