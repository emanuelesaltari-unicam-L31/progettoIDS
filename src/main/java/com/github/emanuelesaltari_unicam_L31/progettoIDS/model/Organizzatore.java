package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ORGANIZZATORE")
public class Organizzatore extends Staff {

    public Organizzatore() {
    }

    public Organizzatore(String username, String password) {
        super(username, password);
    }
}
