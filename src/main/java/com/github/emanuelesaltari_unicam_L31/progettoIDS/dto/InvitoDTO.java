package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

import java.time.LocalDateTime;

public class InvitoDTO {

    private final int id;
    private final String teamProponente;
    private final LocalDateTime data;

    public InvitoDTO(int id, String teamProponente, LocalDateTime data) {
        this.id = id;
        this.teamProponente = teamProponente;
        this.data = data;
    }

    public int getId() {
        return id;
    }

    public String getTeamProponente() {
        return teamProponente;
    }

    public LocalDateTime getData() {
        return data;
    }
}
