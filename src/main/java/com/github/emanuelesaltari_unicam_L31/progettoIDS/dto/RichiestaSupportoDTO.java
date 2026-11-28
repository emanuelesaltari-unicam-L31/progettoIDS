package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class RichiestaSupportoDTO {

    private final int id;
    private final String messaggio;
    private final String teamNome;
    private final String idCall;

    public RichiestaSupportoDTO(int id, String messaggio, String teamNome, String idCall) {
        this.id = id;
        this.messaggio = messaggio;
        this.teamNome = teamNome;
        this.idCall = idCall;
    }

    public int getId() {
        return id;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public String getTeamNome() {
        return teamNome;
    }

    public String getIdCall() {
        return idCall;
    }
}
