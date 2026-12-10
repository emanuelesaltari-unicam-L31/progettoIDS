package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

public class Sottomissione {

    private int id;
    private String dati;
    private int punteggio;
    private String giudizio;
    private Team team;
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
