package it.university.hackhub.boundary;

import it.university.hackhub.dto.EsitoDTO;
import it.university.hackhub.handler.CreaHackathonHandler;
import it.university.hackhub.model.Giudice;
import it.university.hackhub.model.Mentore;
import it.university.hackhub.model.Organizzatore;

import java.time.LocalDateTime;
import java.util.List;

public class ICreaHackathon {

    private final CreaHackathonHandler handler;

    public ICreaHackathon(CreaHackathonHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO creaHackathon(String nome,
                                  String regolamento,
                                  LocalDateTime scadenzaIscrizioni,
                                  LocalDateTime dataInizio,
                                  LocalDateTime dataFine,
                                  String luogo,
                                  double premioDenaro,
                                  int dimensioneTeam,
                                  Organizzatore organizzatore,
                                  Giudice giudice,
                                  List<Mentore> mentori) {
        return handler.creaHackathon(nome, regolamento, scadenzaIscrizioni, dataInizio, dataFine,
                luogo, premioDenaro, dimensioneTeam, organizzatore, giudice, mentori);
    }
}
