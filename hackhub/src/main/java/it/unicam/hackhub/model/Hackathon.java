package it.unicam.hackhub.model;

import it.unicam.hackhub.model.stato.HackathonState;
import it.unicam.hackhub.model.stato.InIscrizioneState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hackathon {
    private Long id;
    private final String nome;
    private final String regolamento;
    private final LocalDate scadenzaIscrizioni;
    private final LocalDate dataInizio;
    private final LocalDate dataFine;
    private final String luogo;
    private final BigDecimal premio;
    private final int dimensioneMaxTeam;
    private final MembroStaff organizzatore;
    private final MembroStaff giudice;
    private final List<MembroStaff> mentori;
    private final List<Team> teamIscritti = new ArrayList<>();
    private HackathonState stato;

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
        this.stato = new InIscrizioneState(); // ogni hackathon nasce "in iscrizione"
    }

    // ---- operazioni che dipendono dallo stato: vengono delegate (pattern State)
    public void iscriviTeam(Team team, LocalDate oggi) {
        stato.iscriviTeam(this, team, oggi);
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

    public void setStato(HackathonState stato) { this.stato = stato; }

    // ---- getter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public HackathonState getStato() { return stato; }
}