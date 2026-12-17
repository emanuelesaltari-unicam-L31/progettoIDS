package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

import java.util.List;

public class AggiungiMentoreRequest {

    private int idHackathon;
    private List<Integer> idMentori;

    public int getIdHackathon() {
        return idHackathon;
    }

    public void setIdHackathon(int idHackathon) {
        this.idHackathon = idHackathon;
    }

    public List<Integer> getIdMentori() {
        return idMentori;
    }

    public void setIdMentori(List<Integer> idMentori) {
        this.idMentori = idMentori;
    }

}
