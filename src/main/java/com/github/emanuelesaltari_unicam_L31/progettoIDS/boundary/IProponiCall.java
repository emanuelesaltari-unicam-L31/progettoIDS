package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ProponiCallHandler;

public class IProponiCall {

    private final ProponiCallHandler handler;

    public IProponiCall(ProponiCallHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO proponiCall(int idRichiestaSupporto, String slot) {
        return handler.proponiCall(idRichiestaSupporto, slot);
    }
}
