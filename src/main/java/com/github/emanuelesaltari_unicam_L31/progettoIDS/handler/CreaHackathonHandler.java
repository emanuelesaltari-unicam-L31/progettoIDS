package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;

@Service
@Transactional
public class CreaHackathonHandler {

    private final HackathonPersistence hackathonPersistence;

    public CreaHackathonHandler(HackathonPersistence hackathonPersistence) {
        this.hackathonPersistence = hackathonPersistence;
    }

    public EsitoDTO creaHackathon(HackathonDTO hackathonDTO) {
        if (!checkHackathon(hackathonDTO)) {
            return new EsitoDTO(false, "Dati dell'hackathon non validi");
        }

        Hackathon hackathon = new Hackathon();
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaStaff(hackathonDTO.getOrganizzatore(), hackathonDTO.getGiudice(),
                hackathonDTO.getMentori());
        hackathon.impostaNome(hackathonDTO.getNome());
        hackathon.impostaRegole(hackathonDTO.getRegolamento());
        hackathon.impostaLuogo(hackathonDTO.getLuogo());
        hackathon.impostaScadenzaIscrizioni(hackathonDTO.getScadenzaIscrizioni());
        hackathon.impostaInizioFine(hackathonDTO.getDataInizio(), hackathonDTO.getDataFine());
        hackathon.impostaPremio(hackathonDTO.getPremioDenaro());
        hackathon.impostaDimensioneTeam(hackathonDTO.getDimensioneTeam());

        hackathonPersistence.salvaHackathon(hackathon);
        return new EsitoDTO(true, "Hackathon creato");
    }

    private boolean checkHackathon(HackathonDTO hackathonDTO) {
        if (hackathonDTO == null) {
            return false;
        }
        if (isBlank(hackathonDTO.getNome())
                || isBlank(hackathonDTO.getRegolamento())
                || isBlank(hackathonDTO.getLuogo())) {
            return false;
        }
        if (hackathonDTO.getScadenzaIscrizioni() == null
                || hackathonDTO.getDataInizio() == null
                || hackathonDTO.getDataFine() == null) {
            return false;
        }
        if (hackathonDTO.getScadenzaIscrizioni().isAfter(hackathonDTO.getDataInizio())
                || !hackathonDTO.getDataInizio().isBefore(hackathonDTO.getDataFine())) {
            return false;
        }
        if (hackathonDTO.getPremioDenaro() < 0 || hackathonDTO.getDimensioneTeam() < 1) {
            return false;
        }
        if (hackathonDTO.getOrganizzatore() == null || hackathonDTO.getGiudice() == null) {
            return false;
        }
        if (hackathonDTO.getMentori() == null || hackathonDTO.getMentori().isEmpty()) {
            return false;
        }
        for (Mentore mentore : hackathonDTO.getMentori()) {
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
