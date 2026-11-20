package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

public class ModificaStatoHackathonHandler {

    private final HackathonPersistence hackathonPersistence;

    public ModificaStatoHackathonHandler(HackathonPersistence hackathonPersistence) {
        this.hackathonPersistence = hackathonPersistence;
    }

    public List<HackathonDTO> richiediHackathon(Organizzatore organizzatore) {
        List<Hackathon> hackathons = hackathonPersistence.ottieniHackathon(organizzatore);
        if (hackathons == null) {
            return List.of();
        }
        List<HackathonDTO> risultato = new ArrayList<>();
        for (Hackathon hackathon : hackathons) {
            risultato.add(new HackathonDTO(hackathon.getNome(), hackathon.getStato()));
        }
        return risultato;
    }

    public StatoHackathon modificaStato(Hackathon hackathon) {
        if (hackathon == null) {
            return null;
        }
        return hackathon.getStatoSuccessivo();
    }

    public EsitoDTO avanzaStato(Hackathon hackathon) {
        if (hackathon == null || !hackathon.avanzaStato()) {
            return new EsitoDTO(false, "Operazione non valida");
        }

        hackathon.notifyAggiornamentoStato();
        return new EsitoDTO(true, "Stato dell'hackathon aggiornato");
    }
}
