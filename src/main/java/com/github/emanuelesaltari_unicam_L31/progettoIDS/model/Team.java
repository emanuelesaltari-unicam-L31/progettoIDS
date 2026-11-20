package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

public class Team implements Subscriber {

    private final String nome;

    public Team(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public void update(Hackathon context) {
        // Il team non mantiene stato locale da aggiornare in questa iterazione.
    }
}
