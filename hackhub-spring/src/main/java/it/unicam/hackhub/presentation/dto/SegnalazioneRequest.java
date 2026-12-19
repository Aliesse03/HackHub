package it.unicam.hackhub.presentation.dto;

/** Corpo di POST /api/staff/hackathon/{id}/segnalazioni (UC18). */
public record SegnalazioneRequest(Long idTeam, String motivazione) { }