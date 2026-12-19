package it.unicam.hackhub.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Trasforma le eccezioni del modello e dei service in risposte HTTP chiare,
 * così chi usa le API (Postman) vede un messaggio e non un errore 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Dati sbagliati (es. date nell'ordine sbagliato, punteggio fuori intervallo): 400. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datiNonValidi(IllegalArgumentException e) {
        return risposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Operazione non permessa in questo momento (es. lo stato dell'hackathon non lo consente): 409. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> nonPermesso(IllegalStateException e) {
        return risposta(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Oggetto inesistente (hackathon, team, utente...): 404. */
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> nonTrovato(NoSuchElementException e) {
        return risposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** I controlli di @Valid non sono passati (es. registrazione con email non valida): 400. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validazione(MethodArgumentNotValidException e) {
        String messaggio = e.getBindingResult().getFieldErrors().isEmpty()
                ? "Dati non validi"
                : e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return risposta(HttpStatus.BAD_REQUEST, messaggio);
    }

    private ResponseEntity<Map<String, String>> risposta(HttpStatus stato, String messaggio) {
        return ResponseEntity.status(stato).body(Map.of("errore", messaggio == null ? "Errore" : messaggio));
    }
}