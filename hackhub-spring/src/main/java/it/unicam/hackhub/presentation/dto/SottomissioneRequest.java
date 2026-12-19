package it.unicam.hackhub.presentation.dto;

/** Corpo di POST /api/hackathon/{id}/sottomissione (UC08, UC09). */
public record SottomissioneRequest(String descrizione, String link) { }