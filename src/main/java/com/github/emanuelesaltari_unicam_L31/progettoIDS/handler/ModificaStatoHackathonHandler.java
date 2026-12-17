package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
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
        if (hackathon == null) {
            return new EsitoDTO(false, "Hackathon non valido");
        }

        if (!hackathon.avanzaStato()) {
            if (hackathon.getStato() == StatoHackathon.CONCLUSO) {
                return new EsitoDTO(false, "Hackathon già concluso");
            }
            StatoHackathon statoSuccessivo = hackathon.getStatoSuccessivo();
            if (statoSuccessivo == null) {
                return new EsitoDTO(false, "Stato dell'hackathon non avanzabile");
            }
            if (statoSuccessivo == StatoHackathon.CONCLUSO && hackathon.getTeamVincitore() == null) {
                return new EsitoDTO(false, "Team vincitore non proclamato");
            }
            return new EsitoDTO(false, "Operazione non valida");
        }

        hackathonPersistence.aggiornaHackathon(hackathon);
        hackathon.notifyAggiornamentoStato();
        return new EsitoDTO(true, "Stato dell'hackathon aggiornato");
    }
}
