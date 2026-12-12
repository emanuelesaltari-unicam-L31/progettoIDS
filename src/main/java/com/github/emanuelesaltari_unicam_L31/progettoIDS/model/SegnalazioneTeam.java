package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class SegnalazioneTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String motivazione;
    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;
    @ManyToOne
    @JoinColumn(name = "hackathon_id")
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
