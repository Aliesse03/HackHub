package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.presentation.dto.HackathonResponse;
import it.unicam.hackhub.presentation.dto.SottomissioneRequest;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.service.HackathonService;
import it.unicam.hackhub.service.IscrizioneService;
import it.unicam.hackhub.service.SottomissioneService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/** Endpoint degli hackathon per Visitatore (UC01) e Membro del team (UC07, UC08, UC09). */
@RestController
@RequestMapping("/api/hackathon")
public class HackathonController {
    private final HackathonService hackathonService;
    private final IscrizioneService iscrizioneService;
    private final SottomissioneService sottomissioneService;
    private final UtenteRepository utenteRepository;

    public HackathonController(HackathonService hackathonService, IscrizioneService iscrizioneService,
                               SottomissioneService sottomissioneService, UtenteRepository utenteRepository) {
        this.hackathonService = hackathonService;
        this.iscrizioneService = iscrizioneService;
        this.sottomissioneService = sottomissioneService;
        this.utenteRepository = utenteRepository;
    }

    @GetMapping                                                    // UC01
    public List<HackathonResponse> elenco() {
        return hackathonService.consultaHackathon().stream().map(HackathonResponse::da).toList();
    }

    @PostMapping("/{id}/iscrizione")                               // UC07
    public void iscrivi(@PathVariable Long id, Principal principal) {
        iscrizioneService.iscriviTeam(utente(principal).getId(), id, LocalDate.now());
    }

    @PostMapping("/{id}/sottomissione")                            // UC08 e UC09
    public void inviaSottomissione(@PathVariable Long id, @RequestBody SottomissioneRequest r, Principal principal) {
        sottomissioneService.inviaSottomissione(utente(principal).getId(), id, r.descrizione(), r.link());
    }

    // Principal contiene l'email di chi fa la richiesta (la mette Spring Security)
    private Utente utente(Principal principal) {
        return utenteRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }
}