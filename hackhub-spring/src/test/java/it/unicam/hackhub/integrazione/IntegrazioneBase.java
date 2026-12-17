package it.unicam.hackhub.integrazione;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.service.AggiornaStatoService;
import it.unicam.hackhub.service.CreaHackathonRequest;
import it.unicam.hackhub.service.HackathonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Base dei test di integrazione: si avvia tutta l'applicazione Spring con il database H2 in memoria.
 * Con @Transactional ogni test viene annullato alla fine, quindi il database torna come prima.
 * Nel database ci sono già i dati del DataInitializer: per questo nei test si usano nomi ed email diversi.
 */
@SpringBootTest
@Transactional
abstract class IntegrazioneBase {
    protected final LocalDate oggi = LocalDate.now();

    @Autowired protected StaffRepository staffRepository;
    @Autowired protected UtenteRepository utenteRepository;
    @Autowired protected HackathonRepository hackathonRepository;
    @Autowired protected HackathonService hackathonService;
    @Autowired protected AggiornaStatoService aggiornaStatoService;

    protected MembroStaff staff(String nome, String email) {
        return staffRepository.save(new MembroStaff(nome, "Test", email, "pw"));
    }

    protected Utente utente(String nome, String email) {
        return utenteRepository.save(new Utente(nome, "Test", email, "pw"));
    }

    /** Richiesta di UC12 valida: iscrizioni tra 5 giorni, inizio tra 10, fine tra 12. */
    protected CreaHackathonRequest richiesta(String nome, int dimensioneMaxTeam, MembroStaff giudice, MembroStaff mentore) {
        return new CreaHackathonRequest(nome, "Regole", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12),
                "Camerino", new BigDecimal("500"), dimensioneMaxTeam, giudice.getId(), List.of(mentore.getId()));
    }

    protected Hackathon creaHackathon(String nome, MembroStaff organizzatore, MembroStaff giudice, MembroStaff mentore) {
        return hackathonService.creaHackathon(organizzatore.getId(), richiesta(nome, 4, giudice, mentore));
    }

    /** Il Tempo (UC20) porta l'hackathon "in corso". */
    protected void portaInCorso() {
        aggiornaStatoService.aggiornaTutti(oggi.plusDays(11));
    }

    /** Il Tempo (UC20) porta l'hackathon "in valutazione". */
    protected void portaInValutazione() {
        aggiornaStatoService.aggiornaTutti(oggi.plusDays(13));
        hackathonRepository.flush();   // scrive nel database le sottomissioni, così hanno un id
    }
}
