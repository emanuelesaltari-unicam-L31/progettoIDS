package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ProclamaVincitoreHandler;

public class IProclamaVincitore {

    private final ProclamaVincitoreHandler handler;

    public IProclamaVincitore(ProclamaVincitoreHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO proclamaVincitore(int idHackathon, int idTeam) {
        return handler.proclamaVincitore(idHackathon, idTeam);
    }
}
