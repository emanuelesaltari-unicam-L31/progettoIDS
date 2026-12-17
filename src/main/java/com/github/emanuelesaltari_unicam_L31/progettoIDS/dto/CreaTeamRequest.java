package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class CreaTeamRequest {

    private String nome;
    private String descrizione;
    private String coordinatePagamento;
    private int idUtente;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getCoordinatePagamento() {
        return coordinatePagamento;
    }

    public void setCoordinatePagamento(String coordinatePagamento) {
        this.coordinatePagamento = coordinatePagamento;
    }

    public int getIdUtente() {
        return idUtente;
    }

    public void setIdUtente(int idUtente) {
        this.idUtente = idUtente;
    }

}
