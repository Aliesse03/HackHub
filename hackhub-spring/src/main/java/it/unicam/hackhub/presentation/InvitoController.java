package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.service.TeamService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** UC06 Rispondi a invito. */
@RestController
@RequestMapping("/api/inviti")
public class InvitoController {
    private final TeamService teamService;
    private final UtenteRepository utenteRepository;

    public InvitoController(TeamService teamService, UtenteRepository utenteRepository) {
        this.teamService = teamService;
        this.utenteRepository = utenteRepository;
    }

    @GetMapping
    public List<Map<String, Object>> elenco(Principal principal) {
        return teamService.invitiRicevuti(utente(principal).getId()).stream()
                .map(i -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", i.getId());
                    m.put("team", i.getTeam().getNome());
                    m.put("dataInvio", i.getDataInvio());
                    m.put("stato", i.getStato().name());
                    return m;
                }).toList();
    }

    @PostMapping("/{id}/accetta")
    public void accetta(@PathVariable Long id, Principal principal) {
        teamService.rispondiInvito(utente(principal).getId(), id, true);
    }

    @PostMapping("/{id}/rifiuta")
    public void rifiuta(@PathVariable Long id, Principal principal) {
        teamService.rispondiInvito(utente(principal).getId(), id, false);
    }

    private Utente utente(Principal principal) {
        return utenteRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }
}