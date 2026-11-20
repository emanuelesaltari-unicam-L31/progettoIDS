package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;

public class HackathonDTO {

    private final String nome;
    private final StatoHackathon stato;

    public HackathonDTO(String nome, StatoHackathon stato) {
        this.nome = nome;
        this.stato = stato;
    }

    public String getNome() {
        return nome;
    }

    public StatoHackathon getStato() {
        return stato;
    }
}
