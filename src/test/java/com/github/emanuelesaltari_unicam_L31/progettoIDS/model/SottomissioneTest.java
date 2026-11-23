package com.github.emanuelesaltari_unicam_L31.progettoIDS.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SottomissioneTest {

    @Test
    void unaSottomissioneAppenaCreataNonEValutata() {
        Sottomissione sottomissione = new Sottomissione(
                "Progetto Alpha", new Team("Team Alpha"), new Hackathon());

        assertFalse(sottomissione.isValutata());
        assertEquals(0, sottomissione.getPunteggio());
        assertNull(sottomissione.getGiudizio());
    }

    @Test
    void impostaPunteggioEGiudizioRendeValutataLaSottomissione() {
        Sottomissione sottomissione = new Sottomissione(
                "Progetto Alpha", new Team("Team Alpha"), new Hackathon());

        sottomissione.setPunteggio(8);
        sottomissione.setGiudizio("Ottimo lavoro");

        assertTrue(sottomissione.isValutata());
        assertEquals(8, sottomissione.getPunteggio());
        assertEquals("Ottimo lavoro", sottomissione.getGiudizio());
    }

    @Test
    void unGiudizioVuotoNonRendeValutataLaSottomissione() {
        Sottomissione sottomissione = new Sottomissione(
                "Progetto Alpha", new Team("Team Alpha"), new Hackathon());

        sottomissione.setPunteggio(7);
        sottomissione.setGiudizio(" ");

        assertFalse(sottomissione.isValutata());
    }
}
