package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

public class Team implements Subscriber {

    private int id;
    private final String nome;
    private String coordinatePagamento;

    public Team(String nome) {
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getCoordinatePagamento() {
        return coordinatePagamento;
    }

    public void setCoordinatePagamento(String coordinatePagamento) {
        this.coordinatePagamento = coordinatePagamento;
    }

    @Override
    public void update(Hackathon context) {
        // Il team non mantiene stato locale da aggiornare in questa iterazione.
    }
}
