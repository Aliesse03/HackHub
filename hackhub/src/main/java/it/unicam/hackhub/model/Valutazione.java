package it.unicam.hackhub.model;

import java.time.LocalDateTime;

public class Valutazione {
    private final MembroStaff giudice;
    private final String giudizio;
    private final int punteggio;
    private final LocalDateTime data;

    public Valutazione(MembroStaff giudice, String giudizio, int punteggio, LocalDateTime data) {
        if (giudizio == null || giudizio.isBlank())
            throw new IllegalArgumentException("Il giudizio scritto è obbligatorio");
        if (punteggio < 0 || punteggio > 10)
            throw new IllegalArgumentException("Il punteggio deve essere tra 0 e 10");
        this.giudice = giudice;
        this.giudizio = giudizio;
        this.punteggio = punteggio;
        this.data = data;
    }

    public MembroStaff getGiudice() { return giudice; }
    public String getGiudizio() { return giudizio; }
    public int getPunteggio() { return punteggio; }
    public LocalDateTime getData() { return data; }
}
