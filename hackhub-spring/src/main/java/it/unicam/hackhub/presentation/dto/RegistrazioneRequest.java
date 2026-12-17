package it.unicam.hackhub.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo di POST /api/auth/registrazione (UC02): i controlli li fa Validation con @Valid. */
public record RegistrazioneRequest(
        @NotBlank(message = "Il nome è obbligatorio") String nome,
        @NotBlank(message = "Il cognome è obbligatorio") String cognome,
        @NotBlank(message = "L'email è obbligatoria") @Email(message = "Email non valida") String email,
        @Size(min = 8, message = "La password deve avere almeno 8 caratteri") String password) { }