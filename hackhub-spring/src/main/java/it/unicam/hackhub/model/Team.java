package it.unicam.hackhub.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String nome;
    @OneToMany(mappedBy = "team")
    private List<Utente> membri = new ArrayList<>();

    protected Team() { } // JPA ha bisogno di un costruttore vuoto

    public Team(String nome, Utente fondatore) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Il nome del team è obbligatorio");
        this.nome = nome;
        aggiungiMembro(fondatore);
    }

    public void aggiungiMembro(Utente utente) {
        if (utente.haTeam())
            throw new IllegalStateException(utente.getEmail() + " appartiene già a un team");
        membri.add(utente);
        utente.setTeam(this);
    }

    public int getNumeroMembri() { return membri.size(); }
    public List<Utente> getMembri() { return Collections.unmodifiableList(membri); }
    public Long getId() { return id; }
    public String getNome() { return nome; }
}
