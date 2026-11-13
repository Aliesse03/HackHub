package it.unicam.hackhub.model;

public class MembroStaff {
    private Long id;
    private final String nome;
    private final String cognome;
    private final String email;
    private final String password;

    public MembroStaff(String nome, String cognome, String email, String password) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public String getCognome() { return cognome; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}