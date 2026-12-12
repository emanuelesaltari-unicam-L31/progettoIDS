package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.CreaHackathonHandler;

public class ICreaHackathon {

    private final CreaHackathonHandler handler;

    public ICreaHackathon(CreaHackathonHandler handler) {
        this.handler = handler;
    }

    public EsitoDTO creaHackathon(HackathonDTO hackathonDTO) {
        return handler.creaHackathon(hackathonDTO);
    }
}
