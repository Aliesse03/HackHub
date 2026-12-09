package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.repository.memoria.InMemoryInvitoRepository;
import it.unicam.hackhub.repository.memoria.InMemoryTeamRepository;
import it.unicam.hackhub.repository.memoria.InMemoryUtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TeamServiceTest {
    private TeamService service;
    private Utente paolo, giulia;

    @BeforeEach
    void setUp() {
        UtenteRepository utenti = new InMemoryUtenteRepository();
        paolo = utenti.save(new Utente("Paolo", "Neri", "paolo@x.it", "pw"));
        giulia = utenti.save(new Utente("Giulia", "Blu", "giulia@x.it", "pw"));
        service = new TeamService(new InMemoryTeamRepository(), utenti, new InMemoryInvitoRepository());
    }

    @Test
    void creaTeamRiuscito() {
        Team team = service.creaTeam(paolo.getId(), "I Debugger");
        assertNotNull(team.getId());
        assertEquals(1, team.getNumeroMembri());
        assertTrue(paolo.haTeam());
    }

    @Test
    void nomeGiaUsatoVieneRifiutato() { // sequenza alternativa 4a
        service.creaTeam(paolo.getId(), "I Debugger");
        assertThrows(IllegalArgumentException.class, () -> service.creaTeam(giulia.getId(), "I Debugger"));
    }

    @Test
    void utenteConTeamNonPuoCrearneUnAltro() {
        service.creaTeam(paolo.getId(), "I Debugger");
        assertThrows(IllegalStateException.class, () -> service.creaTeam(paolo.getId(), "Altro team"));
    }

    @Test
    void invitoRiuscitoEInvitoDoppioRifiutato() { // UC05 incluso in UC04
        service.creaTeam(paolo.getId(), "I Debugger");
        Invito invito = service.invitaUtente(paolo.getId(), giulia.getId());
        assertTrue(invito.isInAttesa());
        assertThrows(IllegalStateException.class, () -> service.invitaUtente(paolo.getId(), giulia.getId()));
    }
}
