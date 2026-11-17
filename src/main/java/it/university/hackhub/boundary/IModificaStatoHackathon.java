package it.university.hackhub.boundary;

import it.university.hackhub.dto.EsitoDTO;
import it.university.hackhub.dto.HackathonDTO;
import it.university.hackhub.handler.ModificaStatoHackathonHandler;
import it.university.hackhub.model.Hackathon;
import it.university.hackhub.model.Organizzatore;
import it.university.hackhub.model.StatoHackathon;

import java.util.List;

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
