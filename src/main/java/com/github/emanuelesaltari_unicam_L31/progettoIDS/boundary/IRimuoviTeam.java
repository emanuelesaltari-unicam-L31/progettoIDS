package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.RimuoviTeamHandler;

@RestController
public class IRimuoviTeam {

    private final RimuoviTeamHandler handler;

    public IRimuoviTeam(RimuoviTeamHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO rimuoviTeam(int idHackathon, int idTeam) {
        return handler.rimuoviTeam(idHackathon, idTeam);
    }
}
