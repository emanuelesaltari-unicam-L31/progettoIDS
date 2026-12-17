package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class InviaSottomissioneRequest {

    private int idHackathon;
    private int idTeam;
    private String dati;
    private int idUtente;

    public int getIdHackathon() {
        return idHackathon;
    }

    public void setIdHackathon(int idHackathon) {
        this.idHackathon = idHackathon;
    }

    public int getIdTeam() {
        return idTeam;
    }

    public void setIdTeam(int idTeam) {
        this.idTeam = idTeam;
    }

    public String getDati() {
        return dati;
    }

    public void setDati(String dati) {
        this.dati = dati;
    }

    public int getIdUtente() {
        return idUtente;
    }

    public void setIdUtente(int idUtente) {
        this.idUtente = idUtente;
    }

}
