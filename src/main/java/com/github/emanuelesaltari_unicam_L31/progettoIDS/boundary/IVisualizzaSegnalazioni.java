package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SegnalazioneTeamDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.VisualizzaSegnalazioniHandler;

import java.util.List;

@RestController
public class IVisualizzaSegnalazioni {

    private final VisualizzaSegnalazioniHandler handler;

    public IVisualizzaSegnalazioni(VisualizzaSegnalazioniHandler handler) {
        this.handler = handler;
    }

    public List<SegnalazioneTeamDTO> visualizzaSegnalazioni(int idHackathon, int idOrganizzatore) {
        return handler.visualizzaSegnalazioni(idHackathon, idOrganizzatore);
    }
}
