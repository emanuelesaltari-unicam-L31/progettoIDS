package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.AccettaInvitoHandler;

public class IAccettaInvito {

    private final AccettaInvitoHandler handler;

    public IAccettaInvito(AccettaInvitoHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO accettaInvito(int idInvito, int idUtente) {
        return handler.accettaInvito(idInvito, idUtente);
    }
}
