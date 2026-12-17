package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import org.springframework.web.bind.annotation.RestController;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.MentoreDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.AggiungiMentoreHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;

import java.util.List;

@RestController
public class IAggiungiMentore {

    private final AggiungiMentoreHandler handler;

    public IAggiungiMentore(AggiungiMentoreHandler handler) {
        this.handler = handler;
    }

    public List<HackathonDTO> richiediHackathon(Organizzatore organizzatore) {
        return handler.richiediHackathon(organizzatore);
    }

    public List<MentoreDTO> selezionaHackathon(Hackathon hackathon) {
        return handler.selezionaHackathon(hackathon);
    }

    public EsitoDTO aggiungiMentore(List<Mentore> mentori) {
        return handler.aggiungiMentore(mentori);
    }
}
