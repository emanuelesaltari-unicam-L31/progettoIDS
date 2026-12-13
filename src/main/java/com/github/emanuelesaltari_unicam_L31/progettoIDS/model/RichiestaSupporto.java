package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class RichiestaSupporto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String messaggio;
    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;
    private String idCall;
    @ManyToOne
    @JoinColumn(name = "hackathon_id")
    private Hackathon hackathon;
    @ManyToOne
    @JoinColumn(name = "mentore_id")
    private Mentore mentore;
    @ManyToOne
    @JoinColumn(name = "mittente_id")
    private TeamMember mittente;
    private boolean callAccettata;

    public RichiestaSupporto() {
    }

    public RichiestaSupporto(String messaggio, Team team, Hackathon hackathon) {
        this.messaggio = messaggio;
        this.team = team;
        this.hackathon = hackathon;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public Team getTeam() {
        return team;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    public String getIdCall() {
        return idCall;
    }

    public void setIdCall(String idCall) {
        this.idCall = idCall;
    }

    public Mentore getMentore() {
        return mentore;
    }

    public void setMentore(Mentore mentore) {
        this.mentore = mentore;
    }

    public TeamMember getMittente() {
        return mittente;
    }

    public void compila(String messaggio, Team team, Hackathon hackathon, TeamMember mittente) {
        this.messaggio = messaggio;
        this.team = team;
        this.hackathon = hackathon;
        this.mittente = mittente;
    }

    public boolean isCallAccettata() {
        return callAccettata;
    }

    public void setCallAccettata(boolean callAccettata) {
        this.callAccettata = callAccettata;
    }
}
