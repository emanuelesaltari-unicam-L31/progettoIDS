package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

public class RichiestaSupporto {

    private int id;
    private String messaggio;
    private Team team;
    private String idCall;
    private Hackathon hackathon;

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
}
