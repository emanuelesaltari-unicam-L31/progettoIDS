package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.AccettaCallHandler;

@RestController
public class IAccettaCall {

    private final AccettaCallHandler handler;

    public IAccettaCall(AccettaCallHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO accettaCall(int idRichiestaSupporto, int idUtente) {
        return handler.accettaCall(idRichiestaSupporto, idUtente);
    }
}
