package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MENTORE")
public class Mentore extends Staff {

    public Mentore() {
    }

    public Mentore(String username, String password) {
        super(username, password);
    }

    public void notificaAccettazioneCall(RichiestaSupporto richiestaSupporto) {
        // Notifica diretta al Mentore proponente; il contesto non è Hackathon.
    }
}
