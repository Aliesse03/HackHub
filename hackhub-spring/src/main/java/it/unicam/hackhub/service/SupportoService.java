package it.unicam.hackhub.service;

import it.unicam.hackhub.model.*;
import it.unicam.hackhub.model.calendar.PrenotazioneCall;
import it.unicam.hackhub.model.calendar.ServizioCalendar;
import it.unicam.hackhub.model.stato.StatoHackathon;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.RichiestaSupportoRepository;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

/** UC10 Richiedi supporto, UC16 Visualizza richieste di supporto, UC17 Gestisci richiesta di supporto. */
@Service
@Transactional
public class SupportoService {

    private final RichiestaSupportoRepository richiestaRepository;
    private final HackathonRepository hackathonRepository;
    private final UtenteRepository utenteRepository;
    private final StaffRepository staffRepository;
    private final ServizioCalendar servizioCalendar;   // Spring passa il CalendarAdapter

    public SupportoService(RichiestaSupportoRepository richiestaRepository, HackathonRepository hackathonRepository,
                           UtenteRepository utenteRepository, StaffRepository staffRepository,
                           ServizioCalendar servizioCalendar) {
        this.richiestaRepository = richiestaRepository;
        this.hackathonRepository = hackathonRepository;
        this.utenteRepository = utenteRepository;
        this.staffRepository = staffRepository;
        this.servizioCalendar = servizioCalendar;
    }

    /** UC10 - un membro del team chiede supporto durante l'hackathon. */
    public RichiestaSupporto richiediSupporto(Long idMembro, Long idHackathon, String descrizione) {
        Utente membro = utenteRepository.findById(idMembro)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        if (!membro.haTeam())
            throw new IllegalStateException("Devi appartenere a un team per chiedere supporto");
        Hackathon h = trovaHackathon(idHackathon);
        if (h.getStato().getTipo() != StatoHackathon.IN_CORSO)
            throw new IllegalStateException("Si può chiedere supporto solo durante l'hackathon");
        Team team = membro.getTeam();
        if (h.getTeamIscritti().stream().noneMatch(t -> t.getId().equals(team.getId())))
            throw new IllegalStateException("Il tuo team non è iscritto a questo hackathon");
        return richiestaRepository.save(new RichiestaSupporto(team, h, descrizione, LocalDateTime.now()));
    }

    /** UC16 - il mentore vede le richieste ancora aperte del suo hackathon. */
    @Transactional(readOnly = true)
    public List<RichiestaSupporto> richiesteAperte(Long idMentore, Long idHackathon) {
        Hackathon h = trovaHackathon(idHackathon);
        controllaMentore(trovaStaff(idMentore), h);
        return richiestaRepository.findByHackathonAndStato(h, StatoRichiesta.APERTA);
    }

    /** UC17 - il mentore propone una call: la prenota sul Calendar esterno tramite l'Adapter. */
    public RichiestaSupporto proponiCall(Long idMentore, Long idRichiesta, LocalDateTime inizio, int durataMinuti) {
        MembroStaff mentore = trovaStaff(idMentore);
        RichiestaSupporto r = richiestaRepository.findById(idRichiesta)
                .orElseThrow(() -> new NoSuchElementException("Richiesta di supporto non trovata"));
        Hackathon h = r.getHackathon();
        controllaMentore(mentore, h);
        if (!r.isAperta())
            throw new IllegalStateException("La richiesta ha già una call proposta");
        if (inizio == null || inizio.isBefore(LocalDateTime.now()) || inizio.toLocalDate().isAfter(h.getDataFine()))
            throw new IllegalArgumentException("Data non valida: deve essere futura ed entro la fine dell'hackathon"); // 5a
        if (durataMinuti <= 0)
            throw new IllegalArgumentException("La durata della call deve essere positiva");
        PrenotazioneCall p = servizioCalendar.prenotaCall(mentore, r.getTeam(), inizio, durataMinuti); // 7a nell'adapter
        r.registraCall(mentore, inizio, p.link());
        return r;
    }

    private void controllaMentore(MembroStaff m, Hackathon h) {
        if (h.getMentori().stream().noneMatch(x -> x.getId().equals(m.getId())))
            throw new IllegalStateException("Non sei mentore di questo hackathon");
    }

    private Hackathon trovaHackathon(Long id) {
        return hackathonRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Hackathon non trovato"));
    }

    private MembroStaff trovaStaff(Long id) {
        return staffRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Membro dello staff non trovato"));
    }
}
