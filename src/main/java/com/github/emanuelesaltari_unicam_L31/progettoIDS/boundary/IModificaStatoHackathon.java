package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.ModificaStatoHackathonHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;

import java.util.List;

@RestController
public class IModificaStatoHackathon {

    private final ModificaStatoHackathonHandler handler;

    public IModificaStatoHackathon(ModificaStatoHackathonHandler handler) {
        this.handler = handler;
    }

    public List<HackathonDTO> richiediModificaStato(Organizzatore organizzatore) {
        return handler.richiediHackathon(organizzatore);
    }

    public StatoHackathon modificaStato(Hackathon hackathon) {
        return handler.modificaStato(hackathon);
    }

    public EsitoDTO avanzaStato(Hackathon hackathon) {
        return handler.avanzaStato(hackathon);
    }
}
