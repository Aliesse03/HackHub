package it.unicam.hackhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Valutazione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private MembroStaff giudice;
    @Column(length = 2000)
    private String giudizio;
    private int punteggio;
    private LocalDateTime data;

    protected Valutazione() { } // JPA ha bisogno di un costruttore vuoto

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

    public Long getId() { return id; }
    public MembroStaff getGiudice() { return giudice; }
    public String getGiudizio() { return giudizio; }
    public int getPunteggio() { return punteggio; }
    public LocalDateTime getData() { return data; }
}
