package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import java.time.LocalDateTime;

public class Invito {

    private int id;
    private LocalDateTime data;
    private Team team;
    private Utente utente;

    public Invito() {
    }

    public void compila(Team team, Utente utente) {
        this.team = team;
        this.utente = utente;
        this.data = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public Utente getUtente() {
        return utente;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
    }
}
