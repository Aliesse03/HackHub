package it.unicam.hackhub.integrazione;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.StatoInvito;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.presentation.dto.RegistrazioneRequest;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.service.IscrizioneService;
import it.unicam.hackhub.service.TeamService;
import it.unicam.hackhub.service.UtenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/** UC02 Registrati, UC04 Crea team, UC05 Invita utente, UC06 Rispondi a invito. */
class TeamInvitiRegistrazioneTest extends IntegrazioneBase {
    @Autowired UtenteService utenteService;
    @Autowired TeamService teamService;
    @Autowired IscrizioneService iscrizioneService;
    @Autowired TeamRepository teamRepository;
    @Autowired InvitoRepository invitoRepository;
    @Autowired PasswordEncoder passwordEncoder;

    // ---- UC02 Registrati

    @Test
    void registrazioneSalvaLaPasswordCifrata() {
        Utente u = utenteService.registra(new RegistrazioneRequest("Anna", "Rossi", "anna@test.it", "password123"));
        assertNotNull(u.getId());
        assertTrue(utenteRepository.existsByEmail("anna@test.it"));
        assertNotEquals("password123", u.getPassword());                 // mai in chiaro
        assertTrue(passwordEncoder.matches("password123", u.getPassword()));
    }

    @Test
    void emailGiaRegistrataVieneRifiutata() { // sequenza alternativa di UC02
        utenteService.registra(new RegistrazioneRequest("Anna", "Rossi", "anna@test.it", "password123"));
        assertThrows(IllegalStateException.class, () -> utenteService.registra(
                new RegistrazioneRequest("Anna", "Bis", "anna@test.it", "password456")));
    }

    @Test
    void emailDiUnMembroDelloStaffVieneRifiutata() {
        staff("Marta", "marta@test.it");
        assertThrows(IllegalStateException.class, () -> utenteService.registra(
                new RegistrazioneRequest("Marta", "Rossi", "marta@test.it", "password123")));
    }

    // ---- UC04 Crea team

    @Test
    void creaTeamUtenteDiventaIlPrimoMembro() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Team team = teamService.creaTeam(paolo.getId(), "I Debugger");
        assertNotNull(team.getId());
        assertTrue(teamRepository.existsByNome("I Debugger"));
        assertEquals(1, team.getNumeroMembri());
        assertEquals(team, paolo.getTeam());
    }

    @Test
    void chiHaGiaUnTeamNonNePuoCreareUnAltro() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        assertThrows(IllegalStateException.class, () -> teamService.creaTeam(paolo.getId(), "Altro team"));
    }

    @Test
    void nomeDelTeamGiaUsatoVieneRifiutato() {
        teamService.creaTeam(utente("Paolo", "paolo@test.it").getId(), "I Debugger");
        Utente luisa = utente("Luisa", "luisa@test.it");
        assertThrows(IllegalStateException.class, () -> teamService.creaTeam(luisa.getId(), "I Debugger"));
        assertFalse(luisa.haTeam());
    }

    // ---- UC05 Invita utente e UC06 Rispondi a invito

    @Test
    void invitoAccettatoLUtenteEntraNelTeamEGliAltriInvitiSonoRifiutati() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente luisa = utente("Luisa", "luisa@test.it");
        Utente giada = utente("Giada", "giada@test.it");
        Team debugger = teamService.creaTeam(paolo.getId(), "I Debugger");
        teamService.creaTeam(luisa.getId(), "Le Lambda");

        Invito primo = teamService.invitaUtente(paolo.getId(), giada.getId());
        Invito secondo = teamService.invitaUtente(luisa.getId(), giada.getId());
        assertEquals(2, teamService.invitiRicevuti(giada.getId()).size());

        teamService.rispondiInvito(giada.getId(), primo.getId(), true);
        assertEquals(StatoInvito.ACCETTATO, primo.getStato());
        assertEquals(debugger, giada.getTeam());
        assertEquals(2, debugger.getNumeroMembri());
        assertEquals(StatoInvito.RIFIUTATO, secondo.getStato());          // UC06 passo 4.4
    }

    @Test
    void invitoRifiutatoLUtenteRestaSenzaTeam() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente giada = utente("Giada", "giada@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        Invito invito = teamService.invitaUtente(paolo.getId(), giada.getId());

        teamService.rispondiInvito(giada.getId(), invito.getId(), false);
        assertEquals(StatoInvito.RIFIUTATO, invito.getStato());
        assertFalse(giada.haTeam());
        // a un invito si risponde una volta sola
        assertThrows(IllegalStateException.class, () -> teamService.rispondiInvito(giada.getId(), invito.getId(), true));
    }

    @Test
    void secondoInvitoInAttesaVieneRifiutato() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente giada = utente("Giada", "giada@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        teamService.invitaUtente(paolo.getId(), giada.getId());
        assertThrows(IllegalStateException.class, () -> teamService.invitaUtente(paolo.getId(), giada.getId()));
        assertEquals(1, invitoRepository.findByInvitato(giada).size());
    }

    @Test
    void chiNonHaUnTeamNonPuoInvitare() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente giada = utente("Giada", "giada@test.it");
        assertThrows(IllegalStateException.class, () -> teamService.invitaUtente(paolo.getId(), giada.getId()));
    }

    @Test
    void nonSiRispondeAUnInvitoDiUnAltro() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente giada = utente("Giada", "giada@test.it");
        Utente intruso = utente("Ivo", "ivo@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        Invito invito = teamService.invitaUtente(paolo.getId(), giada.getId());
        assertThrows(IllegalStateException.class, () -> teamService.rispondiInvito(intruso.getId(), invito.getId(), true));
        assertTrue(invito.isInAttesa());
    }

    @Test
    void nonSiInvitaChiHaGiaUnTeam() {
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente luisa = utente("Luisa", "luisa@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        teamService.creaTeam(luisa.getId(), "Le Lambda");
        assertThrows(IllegalStateException.class, () -> teamService.invitaUtente(paolo.getId(), luisa.getId()));
    }

    @Test
    void chiHaGiaUnTeamNonPuoAccettare() { // UC06 4.1a
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente luisa = utente("Luisa", "luisa@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        Invito invito = teamService.invitaUtente(paolo.getId(), luisa.getId());
        teamService.creaTeam(luisa.getId(), "Le Lambda");                // dopo l'invito crea un suo team
        assertThrows(IllegalStateException.class, () -> teamService.rispondiInvito(luisa.getId(), invito.getId(), true));
        assertTrue(invito.isInAttesa());
    }

    @Test
    void nonSiSuperaLaDimensioneMassimaDegliHackathonACuiIlTeamEIscritto() { // UC06 4.2a
        MembroStaff organizzatore = staff("Org", "org@test.it");
        MembroStaff giudice = staff("Giudice", "giudice@test.it");
        MembroStaff mentore = staff("Mentore", "mentore@test.it");
        Hackathon h = hackathonService.creaHackathon(organizzatore.getId(),
                richiesta("Hack Singoli", 1, giudice, mentore));            // team da massimo 1 persona
        Utente paolo = utente("Paolo", "paolo@test.it");
        Utente giada = utente("Giada", "giada@test.it");
        teamService.creaTeam(paolo.getId(), "I Debugger");
        iscrizioneService.iscriviTeam(paolo.getId(), h.getId(), oggi);

        Invito invito = teamService.invitaUtente(paolo.getId(), giada.getId());
        assertThrows(IllegalStateException.class, () -> teamService.rispondiInvito(giada.getId(), invito.getId(), true));
        assertFalse(giada.haTeam());
    }
}
