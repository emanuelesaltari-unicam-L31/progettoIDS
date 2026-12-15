package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class SegnalazioneTeamDTO {

    private final int id;
    private final String motivazione;
    private final String teamNome;
    private final String hackathonNome;

    public SegnalazioneTeamDTO(int id, String motivazione,
                               String teamNome, String hackathonNome) {
        this.id = id;
        this.motivazione = motivazione;
        this.teamNome = teamNome;
        this.hackathonNome = hackathonNome;
    }

    public int getId() {
        return id;
    }

    public String getMotivazione() {
        return motivazione;
    }

    public String getTeamNome() {
        return teamNome;
    }

    public String getHackathonNome() {
        return hackathonNome;
    }
}
