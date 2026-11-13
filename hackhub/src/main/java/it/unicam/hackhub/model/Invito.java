package it.unicam.hackhub.model;

import java.time.LocalDateTime;

public class Invito {
    private Long id;
    private final Team team;
    private final Utente invitato;
    private final LocalDateTime dataInvio;
    private StatoInvito stato = StatoInvito.IN_ATTESA;

    public Invito(Team team, Utente invitato, LocalDateTime dataInvio) {
        if (invitato.haTeam())
            throw new IllegalStateException(invitato.getEmail() + " appartiene già a un team");
        this.team = team;
        this.invitato = invitato;
        this.dataInvio = dataInvio;
    }

    public boolean isInAttesa() { return stato == StatoInvito.IN_ATTESA; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Team getTeam() { return team; }
    public Utente getInvitato() { return invitato; }
    public LocalDateTime getDataInvio() { return dataInvio; }
    public StatoInvito getStato() { return stato; }
}