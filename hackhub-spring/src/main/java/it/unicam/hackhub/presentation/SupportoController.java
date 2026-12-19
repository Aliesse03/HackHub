package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.MembroStaff;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.presentation.dto.CallRequest;
import it.unicam.hackhub.presentation.dto.RichiestaSupportoRequest;
import it.unicam.hackhub.presentation.dto.RichiestaSupportoResponse;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.service.SupportoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.NoSuchElementException;

/** Endpoint del supporto: UC10 (membro del team), UC16 e UC17 (mentore). */
@RestController
public class SupportoController {

    private final SupportoService supportoService;
    private final UtenteRepository utenteRepository;
    private final StaffRepository staffRepository;

    public SupportoController(SupportoService supportoService, UtenteRepository utenteRepository,
                              StaffRepository staffRepository) {
        this.supportoService = supportoService;
        this.utenteRepository = utenteRepository;
        this.staffRepository = staffRepository;
    }

    @PostMapping("/api/hackathon/{id}/richieste-supporto")            // UC10
    @ResponseStatus(HttpStatus.CREATED)
    public RichiestaSupportoResponse richiediSupporto(@PathVariable Long id, @RequestBody RichiestaSupportoRequest r,
                                                      Principal principal) {
        return RichiestaSupportoResponse.da(supportoService.richiediSupporto(utente(principal).getId(), id, r.descrizione()));
    }

    @GetMapping("/api/staff/hackathon/{id}/richieste-supporto")        // UC16
    public List<RichiestaSupportoResponse> richieste(@PathVariable Long id, Principal principal) {
        return supportoService.richiesteAperte(staff(principal).getId(), id).stream()
                .map(RichiestaSupportoResponse::da).toList();
    }

    @PostMapping("/api/staff/richieste-supporto/{id}/call")             // UC17
    public RichiestaSupportoResponse proponiCall(@PathVariable Long id, @RequestBody CallRequest r, Principal principal) {
        return RichiestaSupportoResponse.da(
                supportoService.proponiCall(staff(principal).getId(), id, r.inizio(), r.durataMinuti()));
    }

    // Principal contiene l'email di chi fa la richiesta (la mette Spring Security)
    private Utente utente(Principal principal) {
        return utenteRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }

    private MembroStaff staff(Principal principal) {
        return staffRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new NoSuchElementException("Membro dello staff non trovato"));
    }
}
