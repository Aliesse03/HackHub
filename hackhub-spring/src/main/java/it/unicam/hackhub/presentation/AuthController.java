package it.unicam.hackhub.presentation;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.presentation.dto.RegistrazioneRequest;
import it.unicam.hackhub.service.UtenteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** UC02 Registrati e UC03 Accedi. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UtenteService utenteService;

    public AuthController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @PostMapping("/registrazione")                                 // UC02 (aperto a tutti)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registrati(@Valid @RequestBody RegistrazioneRequest r) {
        Utente u = utenteService.registra(r);
        return Map.of("id", u.getId(), "email", u.getEmail());
    }

    /** UC03: se email e password (HTTP Basic) sono giuste, Spring Security lascia passare e rispondiamo "chi sei". */
    @GetMapping("/accesso")
    public Map<String, Object> accedi(Authentication auth) {
        return Map.of("email", auth.getName(),
                "ruoli", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }
}