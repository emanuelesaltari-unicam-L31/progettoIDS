package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

import java.time.LocalDateTime;
import java.util.List;

public class CreaHackathonHandler {

    private final HackathonPersistence hackathonPersistence;

    public CreaHackathonHandler(HackathonPersistence hackathonPersistence) {
        this.hackathonPersistence = hackathonPersistence;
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
        if (!checkHackathon(nome, regolamento, scadenzaIscrizioni, dataInizio, dataFine,
                luogo, premioDenaro, dimensioneTeam, organizzatore, giudice, mentori)) {
            return new EsitoDTO(false, "Dati dell'hackathon non validi");
        }

        Hackathon hackathon = new Hackathon();
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(organizzatore, giudice, mentori);
        hackathon.impostaNome(nome);
        hackathon.impostaRegole(regolamento);
        hackathon.impostaLuogo(luogo);
        hackathon.impostaScadenzaIscrizioni(scadenzaIscrizioni);
        hackathon.impostaInizioFine(dataInizio, dataFine);
        hackathon.impostaPremio(premioDenaro);
        hackathon.impostaDimensioneTeam(dimensioneTeam);

        hackathonPersistence.salvaHackathon(hackathon);
        return new EsitoDTO(true, "Hackathon creato");
    }

    private boolean checkHackathon(String nome,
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
        if (isBlank(nome) || isBlank(regolamento) || isBlank(luogo)) {
            return false;
        }
        if (scadenzaIscrizioni == null || dataInizio == null || dataFine == null) {
            return false;
        }
        if (scadenzaIscrizioni.isAfter(dataInizio) || !dataInizio.isBefore(dataFine)) {
            return false;
        }
        if (premioDenaro < 0 || dimensioneTeam < 1) {
            return false;
        }
        if (organizzatore == null || giudice == null) {
            return false;
        }
        if (mentori == null || mentori.isEmpty()) {
            return false;
        }
        for (Mentore mentore : mentori) {
            if (mentore == null || isBlank(mentore.getUsername())) {
                return false;
            }
        }
        return true;
    }

    private boolean isBlank(String valore) {
        return valore == null || valore.isBlank();
    }
}
