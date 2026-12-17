package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.SegnalaTeamHandler;

@RestController
public class ISegnalaTeam {

    private final SegnalaTeamHandler handler;

    public ISegnalaTeam(SegnalaTeamHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO segnalaTeam(int idHackathon, int idTeam, String motivazione) {
        return handler.segnalaTeam(idHackathon, idTeam, motivazione);
    }
}
