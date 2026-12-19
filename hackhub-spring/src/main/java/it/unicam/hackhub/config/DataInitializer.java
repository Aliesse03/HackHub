package it.unicam.hackhub.config;

import it.unicam.hackhub.model.*;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.StaffRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Dati di prova caricati a ogni avvio (il database H2 è in memoria e parte vuoto).
 * Tutti gli account hanno la password "password123".
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final String PASSWORD = "password123";

    private final StaffRepository staffRepository;
    private final UtenteRepository utenteRepository;
    private final TeamRepository teamRepository;
    private final HackathonRepository hackathonRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StaffRepository staffRepository, UtenteRepository utenteRepository,
                           TeamRepository teamRepository, HackathonRepository hackathonRepository,
                           PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.utenteRepository = utenteRepository;
        this.teamRepository = teamRepository;
        this.hackathonRepository = hackathonRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (staffRepository.count() > 0) return;   // già caricati

        // lo staff (lo crea la piattaforma, non si registra)
        MembroStaff organizzatore = staff("Paola", "Neri", "organizzatore@hackhub.it");
        MembroStaff giudice = staff("Marco", "Gialli", "giudice@hackhub.it");
        MembroStaff mentore = staff("Sara", "Blu", "mentore@hackhub.it");
        staff("Davide", "Viola", "mentore2@hackhub.it");

        // gli utenti registrati: Mario ha già un team, Giulia e Luca no (per provare gli inviti)
        Utente mario = utente("Mario", "Rossi", "mario@hackhub.it");
        utente("Giulia", "Bianchi", "giulia@hackhub.it");
        utente("Luca", "Verdi", "luca@hackhub.it");
        teamRepository.save(new Team("Alfa", mario));

        // un hackathon ancora in iscrizione, con le date a partire da oggi
        LocalDate oggi = LocalDate.now();
        hackathonRepository.save(new HackathonBuilder()
                .nome("HackHub Winter")
                .regolamento("Team da massimo 3 persone. Il progetto va consegnato con un link al repository.")
                .scadenzaIscrizioni(oggi.plusDays(7))
                .dataInizio(oggi.plusDays(10))
                .dataFine(oggi.plusDays(12))
                .luogo("Camerino")
                .premio(new BigDecimal("500.00"))
                .dimensioneMaxTeam(3)
                .organizzatore(organizzatore)
                .giudice(giudice)
                .mentori(List.of(mentore))
                .build());
    }

    private MembroStaff staff(String nome, String cognome, String email) {
        return staffRepository.save(new MembroStaff(nome, cognome, email, passwordEncoder.encode(PASSWORD)));
    }

    private Utente utente(String nome, String cognome, String email) {
        return utenteRepository.save(new Utente(nome, cognome, email, passwordEncoder.encode(PASSWORD)));
    }
}