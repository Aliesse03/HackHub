package it.unicam.hackhub.model;

import java.time.LocalDateTime;

public class Sottomissione {
    private Long id;
    private final Team team;
    private String descrizione;
    private String link;
    private final LocalDateTime dataInvio;
    private LocalDateTime dataUltimaModifica;

    public Sottomissione(Team team, String descrizione, String link, LocalDateTime adesso) {
        this.team = team;
        this.dataInvio = adesso;
        aggiorna(descrizione, link, adesso);
    }

    /** UC09 - Aggiorna sottomissione */
    public void aggiorna(String descrizione, String link, LocalDateTime adesso) {
        if (descrizione == null || descrizione.isBlank() || link == null || link.isBlank())
            throw new IllegalArgumentException("Descrizione e link sono obbligatori");
        this.descrizione = descrizione;
        this.link = link;
        this.dataUltimaModifica = adesso;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Team getTeam() { return team; }
    public String getDescrizione() { return descrizione; }
    public String getLink() { return link; }
    public LocalDateTime getDataInvio() { return dataInvio; }
    public LocalDateTime getDataUltimaModifica() { return dataUltimaModifica; }
}
