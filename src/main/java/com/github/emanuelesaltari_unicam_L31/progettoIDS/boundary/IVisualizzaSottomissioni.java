package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SottomissioneDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaSottomissioniHandler;

import java.util.List;

@RestController
public class IVisualizzaSottomissioni {

    private final VisualizzaSottomissioniHandler handler;

    public IVisualizzaSottomissioni(VisualizzaSottomissioniHandler handler) {
        this.handler = handler;
    }

    public List<SottomissioneDTO> visualizzaSottomissioni(int idStaff, int idHackathon) {
        return handler.richiediSottomissioni(idStaff, idHackathon);
    }
}
