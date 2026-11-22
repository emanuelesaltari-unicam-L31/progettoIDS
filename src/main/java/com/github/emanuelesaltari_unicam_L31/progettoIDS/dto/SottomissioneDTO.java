package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class SottomissioneDTO {

    private final int id;
    private final String dati;
    private final int punteggio;
    private final String giudizio;
    private final String teamNome;

    public SottomissioneDTO(int id, String dati, int punteggio, String giudizio, String teamNome) {
        this.id = id;
        this.dati = dati;
        this.punteggio = punteggio;
        this.giudizio = giudizio;
        this.teamNome = teamNome;
    }

    public int getId() {
        return id;
    }

    public String getDati() {
        return dati;
    }

    public int getPunteggio() {
        return punteggio;
    }

    public String getGiudizio() {
        return giudizio;
    }

    public String getTeamNome() {
        return teamNome;
    }
}
