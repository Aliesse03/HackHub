package it.unicam.hackhub.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Sottomissione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Team team;
    @Column(length = 5000)
    private String descrizione;
    private String link;
    private LocalDateTime dataInvio;
    private LocalDateTime dataUltimaModifica;
    @OneToOne(cascade = CascadeType.ALL)
    private Valutazione valutazione; // null finché il giudice non valuta

    protected Sottomissione() { } // JPA ha bisogno di un costruttore vuoto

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

    public void setValutazione(Valutazione v) {
        if (valutazione != null)
            throw new IllegalStateException("Questa sottomissione è già stata valutata");
        this.valutazione = v;
    }

    public boolean isValutata() { return valutazione != null; }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public String getDescrizione() { return descrizione; }
    public String getLink() { return link; }
    public LocalDateTime getDataInvio() { return dataInvio; }
    public LocalDateTime getDataUltimaModifica() { return dataUltimaModifica; }
    public Valutazione getValutazione() { return valutazione; }
}
