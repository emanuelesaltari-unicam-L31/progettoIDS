package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.InviaSottomissioneHandler;

public class IInviaSottomissione {

    private final InviaSottomissioneHandler handler;

    public IInviaSottomissione(InviaSottomissioneHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO inviaSottomissione(int idHackathon, int idTeam, String dati, int idUtente) {
        return handler.inviaSottomissione(idHackathon, idTeam, dati, idUtente);
    }
}
