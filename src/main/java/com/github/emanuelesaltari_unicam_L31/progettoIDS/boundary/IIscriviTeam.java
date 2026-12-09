package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.IscriviTeamHandler;

public class IIscriviTeam {

    private final IscriviTeamHandler handler;

    public IIscriviTeam(IscriviTeamHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO iscriviTeam(int idHackathon, int idUtente) {
        return handler.iscriviTeam(idHackathon, idUtente);
    }
}
