package com.example.forms;
public class usuario {
    private String nome;
    private String email;
    private String fotoUrl;

    public usuario(String nome, String email, String fotoUrl) {
        this.nome = nome;
        this.email = email;
        this.fotoUrl = fotoUrl;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getFotoUrl() { return fotoUrl; }
}
