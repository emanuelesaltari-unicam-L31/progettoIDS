package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.RichiestaSupportoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaRichiesteSupportoHandler;

import java.util.List;

@RestController
public class IVisualizzaRichiesteSupporto {

    private final VisualizzaRichiesteSupportoHandler handler;

    public IVisualizzaRichiesteSupporto(VisualizzaRichiesteSupportoHandler handler) {
        this.handler = handler;
    }

    public List<RichiestaSupportoDTO> visualizzaRichiesteSupporto(int idStaff, int idHackathon) {
        return handler.richiediRichiesteSupporto(idStaff, idHackathon);
    }
}
