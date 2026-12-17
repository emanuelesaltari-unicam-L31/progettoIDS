package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.IscriviTeamHandler;

@RestController
public class IIscriviTeam {

    private final IscriviTeamHandler handler;

    public IIscriviTeam(IscriviTeamHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO iscriviTeam(int idHackathon, int idUtente) {
        return handler.iscriviTeam(idHackathon, idUtente);
    }
}
