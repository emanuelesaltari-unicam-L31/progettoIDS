package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;

public interface CalendarGateway {

    String prenotaSlot(RichiestaSupporto richiestaSupporto, String slot);

    boolean confermaSlot(RichiestaSupporto richiestaSupporto);
}
