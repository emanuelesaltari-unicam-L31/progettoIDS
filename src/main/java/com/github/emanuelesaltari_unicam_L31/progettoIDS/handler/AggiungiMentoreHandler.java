package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.web.context.annotation.RequestScope;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.MentoreDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@RequestScope
@Transactional
public class AggiungiMentoreHandler {

    private final HackathonPersistence hackathonPersistence;
    private Hackathon hackathonSelezionato;

    public AggiungiMentoreHandler(HackathonPersistence hackathonPersistence) {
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

    public List<MentoreDTO> selezionaHackathon(Hackathon hackathon) {
        if (hackathon == null) {
            return List.of();
        }

        hackathonSelezionato = hackathonPersistence.ottieniHackathon(hackathon.getId());
        if (hackathonSelezionato == null) {
            return List.of();
        }

        List<MentoreDTO> risultato = new ArrayList<>();
        for (Mentore mentore : hackathonSelezionato.getMentori()) {
            risultato.add(new MentoreDTO(mentore.getUsername()));
        }
        return risultato;
    }

    public EsitoDTO aggiungiMentore(List<Mentore> mentori) {
        if (hackathonSelezionato == null) {
            return new EsitoDTO(false, "Nessun hackathon selezionato");
        }
        if (mentori == null || mentori.isEmpty()) {
            return new EsitoDTO(false, "Nessun mentore selezionato");
        }

        List<Mentore> validati = new ArrayList<>();
        for (Mentore mentore : mentori) {
            if (!checkMentore(mentore) || validati.contains(mentore)) {
                return new EsitoDTO(false, "Dati del mentore non validi");
            }
            validati.add(mentore);
        }

        for (Mentore mentore : validati) {
            hackathonSelezionato.aggiungiMentore(mentore);
        }
        hackathonPersistence.aggiornaHackathon(hackathonSelezionato);

        hackathonSelezionato.notifyAggiuntaMentore(validati);
        return new EsitoDTO(true, "Mentori aggiunti all'hackathon");
    }

    private boolean checkMentore(Mentore mentore) {
        if (mentore == null || mentore.getUsername() == null || mentore.getUsername().isBlank()) {
            return false;
        }
        return !hackathonSelezionato.getMentori().contains(mentore);
    }
}
