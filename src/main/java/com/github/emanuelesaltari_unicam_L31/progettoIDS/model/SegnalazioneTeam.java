package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

public class SegnalazioneTeam {

    private int id;
    private String motivazione;
    private Team team;
    private Hackathon hackathon;

    public SegnalazioneTeam() {
    }

    public SegnalazioneTeam(Team team, Hackathon hackathon) {
        this.team = team;
        this.hackathon = hackathon;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMotivazione() {
        return motivazione;
    }

    public Team getTeam() {
        return team;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    public void compilaSegnalazione(int idHackathon, int idTeam, String motivazione) {
        if (hackathon == null || hackathon.getId() != idHackathon
                || team == null || team.getId() != idTeam) {
            throw new IllegalArgumentException("Dati della segnalazione non coerenti");
        }
        this.motivazione = motivazione;
    }
}
