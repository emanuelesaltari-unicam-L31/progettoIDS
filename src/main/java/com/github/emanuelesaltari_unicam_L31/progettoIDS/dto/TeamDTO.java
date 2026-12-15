package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class TeamDTO {

    private final int id;
    private final String nome;

    public TeamDTO(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}
