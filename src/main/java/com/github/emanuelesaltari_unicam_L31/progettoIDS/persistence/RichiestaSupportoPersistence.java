package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;

import java.util.List;

public interface RichiestaSupportoPersistence {

    RichiestaSupporto ottieniRichiestaSupporto(int idRichiestaSupporto);

    List<RichiestaSupporto> ottieniRichiesteSupporto(int idHackathon);

    void aggiornaRichiestaSupporto(RichiestaSupporto richiestaSupporto);
}
