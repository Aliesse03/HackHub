package it.unicam.hackhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Un mentore segnala un team che viola il regolamento (UC18); l'organizzatore decide (UC15). */
@Entity
public class Segnalazione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private MembroStaff mentore;

    @ManyToOne
    private Team team;

    @ManyToOne
    private Hackathon hackathon;

    @Column(length = 2000)
    private String motivazione;

    private LocalDateTime data;

    @Enumerated(EnumType.STRING)
    private StatoSegnalazione stato = StatoSegnalazione.APERTA;

    protected Segnalazione() { } // JPA ha bisogno di un costruttore vuoto

    public Segnalazione(MembroStaff mentore, Team team, Hackathon hackathon, String motivazione, LocalDateTime data) {
        if (motivazione == null || motivazione.isBlank())
            throw new IllegalArgumentException("La motivazione è obbligatoria");   // UC18 passo 6
        this.mentore = mentore;
        this.team = team;
        this.hackathon = hackathon;
        this.motivazione = motivazione;
        this.data = data;
    }

    /** UC15 - la segnalazione non porta a conseguenze. */
    public void archivia() {
        controllaAperta();
        this.stato = StatoSegnalazione.ARCHIVIATA;
    }

    /** UC15 - il team viene squalificato. */
    public void squalifica() {
        controllaAperta();
        this.stato = StatoSegnalazione.TEAM_SQUALIFICATO;
    }

    public boolean isAperta() { return stato == StatoSegnalazione.APERTA; }

    private void controllaAperta() {
        if (!isAperta()) throw new IllegalStateException("La segnalazione è già stata gestita");
    }

    public Long getId() { return id; }
    public MembroStaff getMentore() { return mentore; }
    public Team getTeam() { return team; }
    public Hackathon getHackathon() { return hackathon; }
    public String getMotivazione() { return motivazione; }
    public LocalDateTime getData() { return data; }
    public StatoSegnalazione getStato() { return stato; }
}