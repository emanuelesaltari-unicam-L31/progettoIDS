package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CreaHackathonRequest {

    private String nome;
    private String regolamento;
    private LocalDateTime scadenzaIscrizioni;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;
    private String luogo;
    private double premioDenaro;
    private int dimensioneTeam;
    private int idOrganizzatore;
    private int idGiudice;
    private List<Integer> idMentori;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRegolamento() {
        return regolamento;
    }

    public void setRegolamento(String regolamento) {
        this.regolamento = regolamento;
    }

    public LocalDateTime getScadenzaIscrizioni() {
        return scadenzaIscrizioni;
    }

    public void setScadenzaIscrizioni(LocalDateTime scadenzaIscrizioni) {
        this.scadenzaIscrizioni = scadenzaIscrizioni;
    }

    public LocalDateTime getDataInizio() {
        return dataInizio;
    }

    public void setDataInizio(LocalDateTime dataInizio) {
        this.dataInizio = dataInizio;
    }

    public LocalDateTime getDataFine() {
        return dataFine;
    }

    public void setDataFine(LocalDateTime dataFine) {
        this.dataFine = dataFine;
    }

    public String getLuogo() {
        return luogo;
    }

    public void setLuogo(String luogo) {
        this.luogo = luogo;
    }

    public double getPremioDenaro() {
        return premioDenaro;
    }

    public void setPremioDenaro(double premioDenaro) {
        this.premioDenaro = premioDenaro;
    }

    public int getDimensioneTeam() {
        return dimensioneTeam;
    }

    public void setDimensioneTeam(int dimensioneTeam) {
        this.dimensioneTeam = dimensioneTeam;
    }

    public int getIdOrganizzatore() {
        return idOrganizzatore;
    }

    public void setIdOrganizzatore(int idOrganizzatore) {
        this.idOrganizzatore = idOrganizzatore;
    }

    public int getIdGiudice() {
        return idGiudice;
    }

    public void setIdGiudice(int idGiudice) {
        this.idGiudice = idGiudice;
    }

    public List<Integer> getIdMentori() {
        return idMentori;
    }

    public void setIdMentori(List<Integer> idMentori) {
        this.idMentori = idMentori;
    }

}
