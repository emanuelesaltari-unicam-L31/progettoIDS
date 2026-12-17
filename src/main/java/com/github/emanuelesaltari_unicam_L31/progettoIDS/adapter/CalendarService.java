package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import org.springframework.stereotype.Component;

/**
 * Mockup del sistema Calendar esterno.
 * Non e' collegato a un provider reale: simula la risposta del servizio
 * restituendo un identificativo di call.
 */
@Component
public class CalendarService {

    public String bookAppointment(Object dati) {
        if (dati == null) {
            return null;
        }
        return "CALL-" + System.nanoTime();
    }

    public boolean confirmAppointment(Object dati) {
        return dati != null;
    }
}
