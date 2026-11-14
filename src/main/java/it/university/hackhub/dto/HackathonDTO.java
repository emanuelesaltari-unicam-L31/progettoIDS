package it.university.hackhub.dto;

import it.university.hackhub.model.StatoHackathon;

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
