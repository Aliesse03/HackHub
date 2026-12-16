package it.unicam.hackhub.presentation.dto;

import java.time.LocalDateTime;

/** Corpo di POST /api/staff/richieste-supporto/{id}/call (UC17), es. {"inizio":"2026-12-18T15:00","durataMinuti":30}. */
public record CallRequest(LocalDateTime inizio, int durataMinuti) { }
