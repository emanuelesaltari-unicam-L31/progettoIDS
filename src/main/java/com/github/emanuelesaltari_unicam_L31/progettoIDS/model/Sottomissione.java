package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Sottomissione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String dati;
    private int punteggio;
    private String giudizio;
    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;
    @ManyToOne
    @JoinColumn(name = "hackathon_id")
    private Hackathon hackathon;

    public Sottomissione() {
    }

    public Sottomissione(String dati, Team team, Hackathon hackathon) {
        this.dati = dati;
        this.team = team;
        this.hackathon = hackathon;
    }

    public void compila(String dati, Team team, Hackathon hackathon) {
        this.dati = dati;
        this.team = team;
        this.hackathon = hackathon;
    }

    public void impostaDati(String dati) {
        this.dati = dati;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDati() {
        return dati;
    }

    public Team getTeam() {
        return team;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    public int getPunteggio() {
        return punteggio;
    }

    public String getGiudizio() {
        return giudizio;
    }

    public boolean isValutata() {
        return giudizio != null && !giudizio.isBlank();
    }

    public void setPunteggio(int punteggio) {
        this.punteggio = punteggio;
    }

    public void setGiudizio(String giudizio) {
        this.giudizio = giudizio;
    }
}
