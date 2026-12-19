package it.unicam.hackhub.model;

import jakarta.persistence.*;

@Entity
public class MembroStaff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String cognome;
    @Column(unique = true, nullable = false)
    private String email;
    private String password;

    protected MembroStaff() { } // JPA ha bisogno di un costruttore vuoto

    public MembroStaff(String nome, String cognome, String email, String password) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCognome() { return cognome; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
