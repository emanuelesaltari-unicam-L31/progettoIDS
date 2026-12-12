package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("GIUDICE")
public class Giudice extends Staff {

    public Giudice() {
    }

    public Giudice(String username, String password) {
        super(username, password);
    }
}
