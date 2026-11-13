package it.unicam.hackhub.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HackathonBuilder {
    // campi senza "private": li legge il costruttore di Hackathon (stesso package)
    String nome;
    String regolamento;
    LocalDate scadenzaIscrizioni;
    LocalDate dataInizio;
    LocalDate dataFine;
    String luogo;
    BigDecimal premio;
    int dimensioneMaxTeam;
    MembroStaff organizzatore;
    MembroStaff giudice;
    List<MembroStaff> mentori = new ArrayList<>();

    public HackathonBuilder nome(String nome) { this.nome = nome; return this; }
    public HackathonBuilder regolamento(String r) { this.regolamento = r; return this; }
    public HackathonBuilder scadenzaIscrizioni(LocalDate d) { this.scadenzaIscrizioni = d; return this; }
    public HackathonBuilder dataInizio(LocalDate d) { this.dataInizio = d; return this; }
    public HackathonBuilder dataFine(LocalDate d) { this.dataFine = d; return this; }
    public HackathonBuilder luogo(String luogo) { this.luogo = luogo; return this; }
    public HackathonBuilder premio(BigDecimal premio) { this.premio = premio; return this; }
    public HackathonBuilder dimensioneMaxTeam(int n) { this.dimensioneMaxTeam = n; return this; }
    public HackathonBuilder organizzatore(MembroStaff o) { this.organizzatore = o; return this; }
    public HackathonBuilder giudice(MembroStaff g) { this.giudice = g; return this; }
    public HackathonBuilder mentori(List<MembroStaff> m) { this.mentori = new ArrayList<>(m); return this; }

    /** Controlla le regole del passo 7 di UC12 e crea l'hackathon. */
    public Hackathon build() {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Il nome è obbligatorio");
        if (scadenzaIscrizioni == null || dataInizio == null || dataFine == null)
            throw new IllegalArgumentException("Le tre date sono obbligatorie");
        if (!scadenzaIscrizioni.isBefore(dataInizio))
            throw new IllegalArgumentException("La scadenza delle iscrizioni deve precedere l'inizio");
        if (!dataInizio.isBefore(dataFine))
            throw new IllegalArgumentException("La data di inizio deve precedere la data di fine");
        if (premio == null || premio.signum() <= 0)
            throw new IllegalArgumentException("Il premio deve essere maggiore di zero");
        if (dimensioneMaxTeam < 1)
            throw new IllegalArgumentException("La dimensione massima del team deve essere almeno 1");
        if (organizzatore == null || giudice == null)
            throw new IllegalArgumentException("Organizzatore e giudice sono obbligatori");
        if (mentori.isEmpty())
            throw new IllegalArgumentException("Serve almeno un mentore");
        if (mentori.contains(giudice))
            throw new IllegalArgumentException("Il giudice non può essere anche mentore");
        return new Hackathon(this);
    }
}