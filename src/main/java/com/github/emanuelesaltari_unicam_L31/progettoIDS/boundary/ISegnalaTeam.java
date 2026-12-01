package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.SegnalaTeamHandler;

public class ISegnalaTeam {

    private final SegnalaTeamHandler handler;

    public ISegnalaTeam(SegnalaTeamHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO segnalaTeam(int idHackathon, int idTeam, String motivazione) {
        return handler.segnalaTeam(idHackathon, idTeam, motivazione);
    }
}
