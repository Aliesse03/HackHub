package it.unicam.hackhub.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Team {
    private Long id;
    private final String nome;
    private final List<Utente> membri = new ArrayList<>();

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
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
}