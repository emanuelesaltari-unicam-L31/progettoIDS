package com.github.emanuelesaltari_unicam_L31.progettoIDS.dto;

public class EsitoDTO {

    private final boolean successo;
    private final String messaggio;

    public EsitoDTO(boolean successo, String messaggio) {
        this.successo = successo;
        this.messaggio = messaggio;
    }

    public boolean isSuccesso() {
        return successo;
    }

    public String getMessaggio() {
        return messaggio;
    }
}
