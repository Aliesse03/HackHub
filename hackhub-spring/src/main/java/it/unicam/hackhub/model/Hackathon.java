package it.unicam.hackhub.model;

import it.unicam.hackhub.model.stato.HackathonState;
import it.unicam.hackhub.model.stato.InIscrizioneState;
import it.unicam.hackhub.model.stato.StatoHackathon;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Hackathon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String nome;
    @Column(length = 5000)
    private String regolamento;
    private LocalDate scadenzaIscrizioni;
    private LocalDate dataInizio;
    private LocalDate dataFine;
    private String luogo;
    private BigDecimal premio;
    private int dimensioneMaxTeam;
    @ManyToOne
    private MembroStaff organizzatore;
    @ManyToOne
    private MembroStaff giudice;
    @ManyToMany
    @JoinTable(name = "hackathon_mentori")
    private List<MembroStaff> mentori = new ArrayList<>();
    @ManyToMany
    @JoinTable(name = "hackathon_iscrizioni")
    private List<Team> teamIscritti = new ArrayList<>();
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "hackathon_id")
    private List<Sottomissione> sottomissioni = new ArrayList<>();
    @ManyToOne
    private Team vincitore;

    @Enumerated(EnumType.STRING)       // questo va nel database
    private StatoHackathon tipoStato;  // questo no: è l'oggetto del pattern State
    @Transient
    private HackathonState stato;

    protected Hackathon() { }          // JPA ha bisogno di un costruttore vuoto

    // si crea solo passando dal Builder
    Hackathon(HackathonBuilder b) {
        this.nome = b.nome;
        this.regolamento = b.regolamento;
        this.scadenzaIscrizioni = b.scadenzaIscrizioni;
        this.dataInizio = b.dataInizio;
        this.dataFine = b.dataFine;
        this.luogo = b.luogo;
        this.premio = b.premio;
        this.dimensioneMaxTeam = b.dimensioneMaxTeam;
        this.organizzatore = b.organizzatore;
        this.giudice = b.giudice;
        this.mentori = new ArrayList<>(b.mentori);
        setStato(new InIscrizioneState()); // ogni hackathon nasce "in iscrizione"
    }

    // ---- operazioni che dipendono dallo stato: vengono delegate (pattern State)
    public void iscriviTeam(Team team, LocalDate oggi) {
        stato.iscriviTeam(this, team, oggi);
    }

    public void inviaSottomissione(Team team, String descrizione, String link, LocalDateTime adesso) {
        stato.inviaSottomissione(this, team, descrizione, link, adesso);
    }

    public void valuta(Sottomissione s, MembroStaff giudice, String giudizio, int punteggio) {
        stato.valuta(this, s, giudice, giudizio, punteggio);
    }

    public void proclamaVincitore(Team team) {
        stato.proclamaVincitore(this, team);
    }

    /** Fa avanzare lo stato finché le date lo richiedono (lo chiama il "Tempo"). */
    public void aggiornaStato(LocalDate oggi) {
        HackathonState prima;
        do {
            prima = stato;
            stato.aggiorna(this, oggi);
        } while (stato != prima);
    }

    // ---- operazioni che non dipendono dallo stato
    public void aggiungiMentore(MembroStaff mentore) {
        if (mentore.equals(giudice))
            throw new IllegalArgumentException("Il giudice non può essere anche mentore");
        if (mentori.contains(mentore))
            throw new IllegalArgumentException("È già mentore di questo hackathon");
        mentori.add(mentore);
    }

    public boolean isStaff(MembroStaff m) {
        return m.equals(organizzatore) || m.equals(giudice) || mentori.contains(m);
    }

    // ---- metodi usati dalle classi stato
    public void registraTeam(Team team) {
        if (teamIscritti.contains(team))
            throw new IllegalStateException("Il team è già iscritto");
        if (team.getNumeroMembri() > dimensioneMaxTeam)
            throw new IllegalStateException("Il team supera la dimensione massima di " + dimensioneMaxTeam);
        teamIscritti.add(team);
    }

    public Sottomissione registraSottomissione(Team team, String descrizione, String link, LocalDateTime adesso) {
        if (!teamIscritti.contains(team))
            throw new IllegalStateException("Il team non è iscritto a questo hackathon");
        for (Sottomissione s : sottomissioni) {
            if (s.getTeam().equals(team)) {       // esiste già: UC09 aggiorna
                s.aggiorna(descrizione, link, adesso);
                return s;
            }
        }
        Sottomissione nuova = new Sottomissione(team, descrizione, link, adesso);
        sottomissioni.add(nuova);
        return nuova;
    }

    public void registraValutazione(Sottomissione s, MembroStaff chi, String giudizio, int punteggio) {
        if (!chi.equals(giudice))
            throw new IllegalStateException("Solo il giudice dell'hackathon può valutare");
        if (!sottomissioni.contains(s))
            throw new IllegalArgumentException("La sottomissione non appartiene a questo hackathon");
        s.setValutazione(new Valutazione(chi, giudizio, punteggio, LocalDateTime.now()));
    }

    public void registraVincitore(Team team) {
        if (!tutteValutate())
            throw new IllegalStateException("Non tutte le sottomissioni sono state valutate");
        boolean haSottomesso = sottomissioni.stream().anyMatch(s -> s.getTeam().equals(team));
        if (!haSottomesso)
            throw new IllegalArgumentException("Il team non ha inviato una sottomissione");
        this.vincitore = team;
    }

    public boolean tutteValutate() {
        return sottomissioni.stream().allMatch(Sottomissione::isValutata);
    }
    /** UC15 - l'organizzatore squalifica un team: esce dall'hackathon insieme alla sua sottomissione. */
    public void squalificaTeam(Team team) {
        if (tipoStato == StatoHackathon.CONCLUSO)
            throw new IllegalStateException("L'hackathon è concluso: non si può squalificare un team");
        if (!teamIscritti.contains(team))
            throw new IllegalArgumentException("Il team non è iscritto a questo hackathon");
        teamIscritti.remove(team);
        sottomissioni.removeIf(s -> s.getTeam().equals(team));
    }
    @PostLoad                          // dopo ogni lettura dal database
    void ricostruisciStato() {
        this.stato = tipoStato.creaStato();
    }

    public void setStato(HackathonState stato) {
        this.stato = stato;
        this.tipoStato = stato.getTipo();
    }

    // ---- getter
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getRegolamento() { return regolamento; }
    public LocalDate getScadenzaIscrizioni() { return scadenzaIscrizioni; }
    public LocalDate getDataInizio() { return dataInizio; }
    public LocalDate getDataFine() { return dataFine; }
    public String getLuogo() { return luogo; }
    public BigDecimal getPremio() { return premio; }
    public int getDimensioneMaxTeam() { return dimensioneMaxTeam; }
    public MembroStaff getOrganizzatore() { return organizzatore; }
    public MembroStaff getGiudice() { return giudice; }
    public List<MembroStaff> getMentori() { return Collections.unmodifiableList(mentori); }
    public List<Team> getTeamIscritti() { return Collections.unmodifiableList(teamIscritti); }
    public List<Sottomissione> getSottomissioni() { return Collections.unmodifiableList(sottomissioni); }
    public Team getVincitore() { return vincitore; }
    public HackathonState getStato() { return stato; }
}