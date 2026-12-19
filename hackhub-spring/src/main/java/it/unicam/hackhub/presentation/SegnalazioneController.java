package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.presentation.dto.SegnalazioneRequest;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.service.SegnalazioneService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** UC18 Segnala team (Mentore) e UC15 Gestisci segnalazione (Organizzatore). */
@RestController
@RequestMapping("/api/staff")
public class SegnalazioneController {
    private final SegnalazioneService segnalazioneService;
    private final StaffRepository staffRepository;

    public SegnalazioneController(SegnalazioneService segnalazioneService, StaffRepository staffRepository) {
        this.segnalazioneService = segnalazioneService;
        this.staffRepository = staffRepository;
    }

    @PostMapping("/hackathon/{id}/segnalazioni")                   // UC18
    @ResponseStatus(HttpStatus.CREATED)
    public void segnala(@PathVariable Long id, @RequestBody SegnalazioneRequest r, Principal principal) {
        segnalazioneService.segnala(staff(principal).getId(), id, r.idTeam(), r.motivazione());
    }

    @GetMapping("/hackathon/{id}/segnalazioni")                    // UC15 passo 1
    public List<Map<String, Object>> elenco(@PathVariable Long id, Principal principal) {
        return segnalazioneService.segnalazioni(staff(principal).getId(), id).stream()
                .map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", s.getId());
                    m.put("team", s.getTeam().getNome());
                    m.put("mentore", s.getMentore().getEmail());
                    m.put("motivazione", s.getMotivazione());
                    m.put("data", s.getData());
                    m.put("stato", s.getStato().name());
                    return m;
                }).toList();
    }

    @PostMapping("/segnalazioni/{id}")                             // UC15: ?squalifica=true oppure false
    public void decidi(@PathVariable Long id, @RequestParam boolean squalifica, Principal principal) {
        segnalazioneService.decidi(staff(principal).getId(), id, squalifica);
    }

    private MembroStaff staff(Principal principal) {
        return staffRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Membro dello staff non trovato"));
    }
}