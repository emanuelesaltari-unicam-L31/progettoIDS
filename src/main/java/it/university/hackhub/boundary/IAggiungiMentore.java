package it.university.hackhub.boundary;

import it.university.hackhub.dto.EsitoDTO;
import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.dto.MentoreDTO;
import it.university.hackhub.handler.AggiungiMentoreHandler;
import it.university.hackhub.model.Hackathon;
import it.university.hackhub.model.Mentore;
import it.university.hackhub.model.Organizzatore;

import java.util.List;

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
