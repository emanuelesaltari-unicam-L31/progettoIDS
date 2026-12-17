package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaHackathonHandler;

import java.util.List;

@RestController
public class IVisualizzaHackathon {

    private final VisualizzaHackathonHandler handler;

    public IVisualizzaHackathon(VisualizzaHackathonHandler handler) {
        this.handler = handler;
    }

    public List<HackathonDTO> visualizzaHackathon() {
        return handler.visualizzaHackathon();
    }
}
