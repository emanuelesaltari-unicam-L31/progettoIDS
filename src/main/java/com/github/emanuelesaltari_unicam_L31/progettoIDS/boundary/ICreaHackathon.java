package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.CreaHackathonHandler;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;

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
