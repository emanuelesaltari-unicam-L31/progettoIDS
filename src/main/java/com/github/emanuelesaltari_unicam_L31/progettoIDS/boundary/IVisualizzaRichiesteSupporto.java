package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.RichiestaSupportoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaRichiesteSupportoHandler;

import java.util.List;

public class IVisualizzaRichiesteSupporto {

    private final VisualizzaRichiesteSupportoHandler handler;

    public IVisualizzaRichiesteSupporto(VisualizzaRichiesteSupportoHandler handler) {
        this.handler = handler;
    }

    public List<RichiestaSupportoDTO> visualizzaRichiesteSupporto(int idStaff, int idHackathon) {
        return handler.richiediRichiesteSupporto(idStaff, idHackathon);
    }
}
