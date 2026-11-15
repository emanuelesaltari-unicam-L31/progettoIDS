package it.university.hackhub.handler;

import it.university.hackhub.dto.EsitoDTO;
import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.dto.MentoreDTO;
import it.university.hackhub.model.Hackathon;
import it.university.hackhub.model.Mentore;
import it.university.hackhub.model.Organizzatore;
import it.university.hackhub.persistence.HackathonPersistence;

import java.util.ArrayList;
import java.util.List;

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
