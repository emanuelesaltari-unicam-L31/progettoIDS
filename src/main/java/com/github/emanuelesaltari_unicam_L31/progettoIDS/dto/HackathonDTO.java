package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;

import java.time.LocalDateTime;
import java.util.List;

public class HackathonDTO {

    private final String nome;
    private final StatoHackathon stato;
    private final String regolamento;
    private final LocalDateTime scadenzaIscrizioni;
    private final LocalDateTime dataInizio;
    private final LocalDateTime dataFine;
    private final String luogo;
    private final double premioDenaro;
    private final int dimensioneTeam;
    private final Organizzatore organizzatore;
    private final Giudice giudice;
    private final List<Mentore> mentori;

    public HackathonDTO(String nome, StatoHackathon stato) {
        this(nome, stato, null, null, null, null, null, 0, 0, null, null, List.of());
    }

    public HackathonDTO(String nome,
                        StatoHackathon stato,
                        LocalDateTime dataInizio,
                        LocalDateTime dataFine,
                        String luogo) {
        this(nome, stato, null, null, dataInizio, dataFine, luogo, 0, 0, null, null, List.of());
    }

    public HackathonDTO(String nome,
                        String regolamento,
                        LocalDateTime scadenzaIscrizioni,
                        LocalDateTime dataInizio,
                        LocalDateTime dataFine,
                        String luogo,
                        double premioDenaro,
                        int dimensioneTeam,
                        Organizzatore organizzatore,
                        Giudice giudice,
                        List<Mentore> mentori) {
        this(nome, null, regolamento, scadenzaIscrizioni, dataInizio, dataFine, luogo,
                premioDenaro, dimensioneTeam, organizzatore, giudice, mentori);
    }

    private HackathonDTO(String nome,
                         StatoHackathon stato,
                         String regolamento,
                         LocalDateTime scadenzaIscrizioni,
                         LocalDateTime dataInizio,
                         LocalDateTime dataFine,
                         String luogo,
                         double premioDenaro,
                         int dimensioneTeam,
                         Organizzatore organizzatore,
                         Giudice giudice,
                         List<Mentore> mentori) {
        this.nome = nome;
        this.stato = stato;
        this.regolamento = regolamento;
        this.scadenzaIscrizioni = scadenzaIscrizioni;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.luogo = luogo;
        this.premioDenaro = premioDenaro;
        this.dimensioneTeam = dimensioneTeam;
        this.organizzatore = organizzatore;
        this.giudice = giudice;
        this.mentori = mentori;
    }

    public String getNome() {
        return nome;
    }

    public StatoHackathon getStato() {
        return stato;
    }

    public String getRegolamento() {
        return regolamento;
    }

    public LocalDateTime getScadenzaIscrizioni() {
        return scadenzaIscrizioni;
    }

    public LocalDateTime getDataInizio() {
        return dataInizio;
    }

    public LocalDateTime getDataFine() {
        return dataFine;
    }

    public String getLuogo() {
        return luogo;
    }

    public double getPremioDenaro() {
        return premioDenaro;
    }

    public int getDimensioneTeam() {
        return dimensioneTeam;
    }

    public Organizzatore getOrganizzatore() {
        return organizzatore;
    }

    public Giudice getGiudice() {
        return giudice;
    }

    public List<Mentore> getMentori() {
        return mentori;
    }
}
