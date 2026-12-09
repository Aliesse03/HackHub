package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.memoria.InMemoryHackathonRepository;
import it.unicam.hackhub.repository.memoria.InMemoryStaffRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HackathonServiceTest {
    private HackathonService service;
    private MembroStaff organizzatore, giudice, mentore;

    @BeforeEach
    void setUp() {
        StaffRepository staff = new InMemoryStaffRepository();
        organizzatore = staff.save(new MembroStaff("Anna", "Rossi", "anna@x.it", "pw"));
        giudice = staff.save(new MembroStaff("Marco", "Bianchi", "marco@x.it", "pw"));
        mentore = staff.save(new MembroStaff("Sara", "Verdi", "sara@x.it", "pw"));
        service = new HackathonService(new InMemoryHackathonRepository(), staff);
    }

    private CreaHackathonRequest richiesta(String nome, LocalDate scadenza, LocalDate inizio, LocalDate fine) {
        return new CreaHackathonRequest(nome, "Regole", scadenza, inizio, fine, "Camerino",
                new BigDecimal("500"), 4, giudice.getId(), List.of(mentore.getId()));
    }

    @Test
    void creaHackathonValidoNasceInIscrizione() {
        LocalDate oggi = LocalDate.now();
        Hackathon h = service.creaHackathon(organizzatore.getId(),
                richiesta("Hack1", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12)));
        assertEquals("in iscrizione", h.getStato().getNome());
        assertEquals(1, service.consultaHackathon().size());
    }

    @Test
    void dateIncoerentiVengonoRifiutate() { // sequenza alternativa 7a
        LocalDate oggi = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> service.creaHackathon(organizzatore.getId(),
                richiesta("Hack2", oggi.plusDays(10), oggi.plusDays(5), oggi.plusDays(12))));
    }

    @Test
    void nomeDuplicatoVieneRifiutato() { // sequenza alternativa 7b
        LocalDate oggi = LocalDate.now();
        service.creaHackathon(organizzatore.getId(), richiesta("Hack3", oggi.plusDays(5), oggi.plusDays(10),
                oggi.plusDays(12)));
        assertThrows(IllegalArgumentException.class, () -> service.creaHackathon(organizzatore.getId(),
                richiesta("Hack3", oggi.plusDays(5), oggi.plusDays(10), oggi.plusDays(12))));
    }
}
