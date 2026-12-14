package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

/**
 * Mockup del sistema Calendar esterno.
 * Non e' collegato a un provider reale: simula la risposta del servizio
 * restituendo un identificativo di call.
 */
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
