package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.presentation.dto.HackathonResponse;
import it.unicam.hackhub.presentation.dto.ValutazioneRequest;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.service.AggiornaStatoService;
import it.unicam.hackhub.service.CreaHackathonRequest;
import it.unicam.hackhub.service.HackathonService;
import it.unicam.hackhub.service.ValutazioneService;
import it.unicam.hackhub.service.VincitoreService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Endpoint riservati allo staff: UC12, UC13, UC11, UC19, UC14 e il "Tempo" (UC20) per la demo. */
@RestController
@RequestMapping("/api/staff")
public class StaffHackathonController {
    private final HackathonService hackathonService;
    private final ValutazioneService valutazioneService;
    private final VincitoreService vincitoreService;
    private final AggiornaStatoService aggiornaStatoService;
    private final StaffRepository staffRepository;

    public StaffHackathonController(HackathonService hackathonService, ValutazioneService valutazioneService,
                                    VincitoreService vincitoreService, AggiornaStatoService aggiornaStatoService,
                                    StaffRepository staffRepository) {
        this.hackathonService = hackathonService;
        this.valutazioneService = valutazioneService;
        this.vincitoreService = vincitoreService;
        this.aggiornaStatoService = aggiornaStatoService;
        this.staffRepository = staffRepository;
    }

    @PostMapping("/hackathon")                                     // UC12
    @ResponseStatus(HttpStatus.CREATED)
    public HackathonResponse crea(@RequestBody CreaHackathonRequest r, Principal principal) {
        return HackathonResponse.da(hackathonService.creaHackathon(staff(principal).getId(), r));
    }

    @PostMapping("/hackathon/{id}/mentori/{idMentore}")            // UC13
    public void aggiungiMentore(@PathVariable Long id, @PathVariable Long idMentore, Principal principal) {
        hackathonService.aggiungiMentore(staff(principal).getId(), id, idMentore);
    }

    @GetMapping("/hackathon/{id}/sottomissioni")                   // UC11
    public List<Map<String, Object>> sottomissioni(@PathVariable Long id, Principal principal) {
        return valutazioneService.visualizzaSottomissioni(staff(principal).getId(), id).stream()
                .map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();   // LinkedHashMap: accetta anche valori null
                    m.put("id", s.getId());
                    m.put("team", s.getTeam().getNome());
                    m.put("descrizione", s.getDescrizione());
                    m.put("link", s.getLink());
                    m.put("dataUltimaModifica", s.getDataUltimaModifica());
                    m.put("punteggio", s.isValutata() ? s.getValutazione().getPunteggio() : null);
                    return m;
                }).toList();
    }

    @PostMapping("/hackathon/{id}/sottomissioni/{sid}/valutazione") // UC19
    public void valuta(@PathVariable Long id, @PathVariable Long sid, @RequestBody ValutazioneRequest r,
                       Principal principal) {
        valutazioneService.valuta(staff(principal).getId(), id, sid, r.giudizio(), r.punteggio());
    }

    @PostMapping("/hackathon/{id}/vincitore/{idTeam}")             // UC14
    public void proclamaVincitore(@PathVariable Long id, @PathVariable Long idTeam, Principal principal) {
        vincitoreService.proclamaVincitore(staff(principal).getId(), id, idTeam);
    }

    /** Solo per la demo: fa "scorrere il tempo" fino alla data indicata (UC20). */
    @PostMapping("/tempo")
    public void tempo(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        aggiornaStatoService.aggiornaTutti(data);
    }

    private MembroStaff staff(Principal principal) {
        return staffRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Membro dello staff non trovato"));
    }
}