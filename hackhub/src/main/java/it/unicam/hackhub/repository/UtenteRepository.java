package it.unicam.hackhub.repository;

import it.unicam.hackhub.model.Utente;

import java.util.List;
import java.util.Optional;

public interface UtenteRepository {
    Utente save(Utente utente);
    Optional<Utente> findById(Long id);
    List<Utente> findAll();
}
