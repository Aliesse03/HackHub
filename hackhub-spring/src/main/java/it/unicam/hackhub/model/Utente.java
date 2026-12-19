package it.unicam.hackhub.model;

import jakarta.persistence.*;

@Entity
public class Utente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String cognome;
    @Column(unique = true, nullable = false)
    private String email;
    private String password;
    @ManyToOne
    private Team team; // null se l'utente non appartiene a nessun team

    protected Utente() { } // JPA ha bisogno di un costruttore vuoto

    public Utente(String nome, String cognome, String email, String password) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
    }

    public boolean haTeam() { return team != null; }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCognome() { return cognome; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Team getTeam() { return team; }
    void setTeam(Team team) { this.team = team; } // la usa solo Team
}
