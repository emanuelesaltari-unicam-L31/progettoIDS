package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.InvitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaInvitiHandler;

import java.util.List;

@RestController
public class IVisualizzaInviti {

    private final VisualizzaInvitiHandler handler;

    public IVisualizzaInviti(VisualizzaInvitiHandler handler) {
        this.handler = handler;
    }

    public List<InvitoDTO> visualizzaInviti(int idUtente) {
        return handler.visualizzaInviti(idUtente);
    }
}
