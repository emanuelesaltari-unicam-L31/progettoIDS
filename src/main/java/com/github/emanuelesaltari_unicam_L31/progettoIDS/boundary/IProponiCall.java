package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ProponiCallHandler;

@RestController
public class IProponiCall {

    private final ProponiCallHandler handler;

    public IProponiCall(ProponiCallHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO proponiCall(int idRichiestaSupporto, String slot, int idMentore) {
        return handler.proponiCall(idRichiestaSupporto, slot, idMentore);
    }
}
