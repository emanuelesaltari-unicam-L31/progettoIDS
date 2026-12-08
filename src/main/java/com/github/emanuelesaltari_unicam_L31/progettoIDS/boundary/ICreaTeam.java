package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.CreaTeamHandler;

public class ICreaTeam {

    private final CreaTeamHandler handler;

    public ICreaTeam(CreaTeamHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO creaTeam(String nome, String descrizione,
                             String coordinatePagamento, int idUtente) {
        return handler.creaTeam(nome, descrizione, coordinatePagamento, idUtente);
    }
}
