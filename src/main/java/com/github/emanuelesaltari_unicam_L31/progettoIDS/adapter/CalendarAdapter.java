package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import org.springframework.stereotype.Component;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;

import java.util.HashMap;
import java.util.Map;

/**
 * Adapter verso il mockup del sistema Calendar esterno.
 * Traduce RichiestaSupporto e slot nel payload atteso da CalendarService.
 */
@Component
public class CalendarAdapter implements CalendarGateway {

    private final CalendarService calendarService;

    public CalendarAdapter(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @Override
    public String prenotaSlot(RichiestaSupporto richiestaSupporto, String slot) {
        Map<String, Object> dati = new HashMap<>();
        dati.put("team", richiestaSupporto.getTeam() == null
                ? null
                : richiestaSupporto.getTeam().getNome());
        dati.put("hackathon", richiestaSupporto.getHackathon() == null
                ? null
                : richiestaSupporto.getHackathon().getNome());
        dati.put("messaggio", richiestaSupporto.getMessaggio());
        dati.put("slot", slot);
        return calendarService.bookAppointment(dati);
    }

    @Override
    public boolean confermaSlot(RichiestaSupporto richiestaSupporto) {
        Map<String, Object> dati = new HashMap<>();
        dati.put("team", richiestaSupporto.getTeam() == null
                ? null
                : richiestaSupporto.getTeam().getNome());
        dati.put("hackathon", richiestaSupporto.getHackathon() == null
                ? null
                : richiestaSupporto.getHackathon().getNome());
        dati.put("messaggio", richiestaSupporto.getMessaggio());
        dati.put("idCall", richiestaSupporto.getIdCall());
        return calendarService.confirmAppointment(dati);
    }
}
