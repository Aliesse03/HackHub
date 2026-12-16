package it.unicam.hackhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Una richiesta di supporto di un team durante un hackathon (UC10); il mentore risponde con una call (UC17). */
@Entity
public class RichiestaSupporto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Team team;
    @ManyToOne
    private Hackathon hackathon;
    @Column(length = 2000)
    private String descrizione;
    private LocalDateTime data;
    @Enumerated(EnumType.STRING)
    private StatoRichiesta stato = StatoRichiesta.APERTA;
    @ManyToOne
    private MembroStaff mentore;       // null finché nessun mentore propone la call
    private LocalDateTime dataCall;
    private String linkCall;

    protected RichiestaSupporto() { } // JPA ha bisogno di un costruttore vuoto

    public RichiestaSupporto(Team team, Hackathon hackathon, String descrizione, LocalDateTime data) {
        if (descrizione == null || descrizione.isBlank())
            throw new IllegalArgumentException("La descrizione della richiesta è obbligatoria");
        this.team = team;
        this.hackathon = hackathon;
        this.descrizione = descrizione;
        this.data = data;
    }

    /** UC17 passo 8: la call è prenotata, la richiesta passa a "Call proposta". */
    public void registraCall(MembroStaff mentore, LocalDateTime inizio, String link) {
        if (!isAperta()) throw new IllegalStateException("La richiesta ha già una call proposta");
        this.mentore = mentore;
        this.dataCall = inizio;
        this.linkCall = link;
        this.stato = StatoRichiesta.CALL_PROPOSTA;
    }

    public boolean isAperta() { return stato == StatoRichiesta.APERTA; }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public Hackathon getHackathon() { return hackathon; }
    public String getDescrizione() { return descrizione; }
    public LocalDateTime getData() { return data; }
    public StatoRichiesta getStato() { return stato; }
    public MembroStaff getMentore() { return mentore; }
    public LocalDateTime getDataCall() { return dataCall; }
    public String getLinkCall() { return linkCall; }
}
