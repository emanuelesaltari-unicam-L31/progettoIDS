package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VisualizzaHackathonHandler {

    private final HackathonPersistence hackathonPersistence;

    public VisualizzaHackathonHandler(HackathonPersistence hackathonPersistence) {
        this.hackathonPersistence = hackathonPersistence;
    }

    public List<HackathonDTO> visualizzaHackathon() {
        List<Hackathon> hackathons = hackathonPersistence.ottieniTuttiHackathon();
        if (hackathons == null || hackathons.isEmpty()) {
            return List.of();
        }

        List<HackathonDTO> risultato = new ArrayList<>();
        for (Hackathon hackathon : hackathons) {
            risultato.add(new HackathonDTO(
                    hackathon.getNome(),
                    hackathon.getStato(),
                    hackathon.getDataInizio(),
                    hackathon.getDataFine(),
                    hackathon.getLuogo()));
        }
        return risultato;
    }
}
