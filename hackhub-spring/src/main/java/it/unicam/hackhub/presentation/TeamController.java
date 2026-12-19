package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.presentation.dto.InvitoRequest;
import it.unicam.hackhub.presentation.dto.TeamRequest;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.service.TeamService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.NoSuchElementException;

/** Endpoint dei team: UC04 Crea team, UC05 Invita utente. */
@RestController
@RequestMapping("/api/team")
public class TeamController {
    private final TeamService teamService;
    private final UtenteRepository utenteRepository;

    public TeamController(TeamService teamService, UtenteRepository utenteRepository) {
        this.teamService = teamService;
        this.utenteRepository = utenteRepository;
    }

    @PostMapping                                                   // UC04
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> creaTeam(@RequestBody TeamRequest r, Principal principal) {
        Team t = teamService.creaTeam(utente(principal).getId(), r.nome());
        return Map.of("id", t.getId(), "nome", t.getNome());
    }

    @PostMapping("/inviti")                                        // UC05
    @ResponseStatus(HttpStatus.CREATED)
    public void invita(@RequestBody InvitoRequest r, Principal principal) {
        teamService.invitaUtente(utente(principal).getId(), r.idInvitato());
    }

    private Utente utente(Principal principal) {
        return utenteRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }
}