package it.unicam.hackhub.service;

import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.presentation.dto.RegistrazioneRequest;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** UC02 Registrati. */
@Service
@Transactional
public class UtenteService {
    private final UtenteRepository utenteRepository;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public UtenteService(UtenteRepository utenteRepository, StaffRepository staffRepository,
                         PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Utente registra(RegistrazioneRequest r) {
        if (utenteRepository.existsByEmail(r.email()) || staffRepository.existsByEmail(r.email()))
            throw new IllegalStateException("Esiste già un account con questa email");   // UC02 alternativa
        // la password non si salva mai in chiaro
        return utenteRepository.save(new Utente(r.nome(), r.cognome(), r.email(), passwordEncoder.encode(r.password())));
    }
}