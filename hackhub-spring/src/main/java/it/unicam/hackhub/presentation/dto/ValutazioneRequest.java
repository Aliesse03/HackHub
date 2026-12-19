package it.unicam.hackhub.presentation.dto;

/** Corpo di POST /api/staff/hackathon/{id}/sottomissioni/{sid}/valutazione (UC19). */
public record ValutazioneRequest(String giudizio, int punteggio) { }