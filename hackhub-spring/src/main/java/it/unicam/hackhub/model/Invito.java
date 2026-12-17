package it.unicam.hackhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Invito {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Team team;
    @ManyToOne
    private Utente invitato;
    private LocalDateTime dataInvio;
    @Enumerated(EnumType.STRING)
    private StatoInvito stato = StatoInvito.IN_ATTESA;

    protected Invito() { } // JPA ha bisogno di un costruttore vuoto

    public Invito(Team team, Utente invitato, LocalDateTime dataInvio) {
        if (invitato.haTeam())
            throw new IllegalStateException(invitato.getEmail() + " appartiene già a un team");
        this.team = team;
        this.invitato = invitato;
        this.dataInvio = dataInvio;
    }

    public boolean isInAttesa() { return stato == StatoInvito.IN_ATTESA; }

    /** UC06 - l'invitato accetta: l'invito non è più in attesa. */
    public void accetta() {
        if (!isInAttesa()) throw new IllegalStateException("Hai già risposto a questo invito");
        this.stato = StatoInvito.ACCETTATO;
    }

    /** UC06 - l'invitato rifiuta. */
    public void rifiuta() {
        if (!isInAttesa()) throw new IllegalStateException("Hai già risposto a questo invito");
        this.stato = StatoInvito.RIFIUTATO;
    }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public Utente getInvitato() { return invitato; }
    public LocalDateTime getDataInvio() { return dataInvio; }
    public StatoInvito getStato() { return stato; }
}
