package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalendarAdapterTest {

    @Test
    void traduceRichiestaESlotNelPayloadDelServizio() {
        Object[] ricevuti = new Object[1];
        CalendarService calendarService = new CalendarService() {
            @Override
            public String bookAppointment(Object dati) {
                ricevuti[0] = dati;
                return "CALL-1";
            }
        };
        CalendarAdapter adapter = new CalendarAdapter(calendarService);

        Team team = new Team("Team Alpha");
        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        RichiestaSupporto richiesta = new RichiestaSupporto(
                "Serve aiuto con l'API", team, hackathon);

        String idCall = adapter.prenotaSlot(richiesta, "2026-12-10T15:00");

        assertEquals("CALL-1", idCall);
        assertInstanceOf(Map.class, ricevuti[0]);
        Map<?, ?> dati = (Map<?, ?>) ricevuti[0];
        assertEquals("Team Alpha", dati.get("team"));
        assertEquals("Hackathon Universitario", dati.get("hackathon"));
        assertEquals("Serve aiuto con l'API", dati.get("messaggio"));
        assertEquals("2026-12-10T15:00", dati.get("slot"));
    }

    @Test
    void traduceRichiestaNelPayloadDiConfermaSlot() {
        Object[] ricevuti = new Object[1];
        CalendarService calendarService = new CalendarService() {
            @Override
            public boolean confirmAppointment(Object dati) {
                ricevuti[0] = dati;
                return true;
            }
        };
        CalendarAdapter adapter = new CalendarAdapter(calendarService);

        Team team = new Team("Team Alpha");
        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        RichiestaSupporto richiesta = new RichiestaSupporto(
                "Serve aiuto con l'API", team, hackathon);
        richiesta.setIdCall("CALL-1");

        boolean confermata = adapter.confermaSlot(richiesta);

        assertTrue(confermata);
        assertInstanceOf(Map.class, ricevuti[0]);
        Map<?, ?> dati = (Map<?, ?>) ricevuti[0];
        assertEquals("Team Alpha", dati.get("team"));
        assertEquals("Hackathon Universitario", dati.get("hackathon"));
        assertEquals("Serve aiuto con l'API", dati.get("messaggio"));
        assertEquals("CALL-1", dati.get("idCall"));
    }

    @Test
    void confermaSlotRiportaIlFallimentoDelCalendar() {
        CalendarService calendarService = new CalendarService() {
            @Override
            public boolean confirmAppointment(Object dati) {
                return false;
            }
        };
        CalendarAdapter adapter = new CalendarAdapter(calendarService);
        RichiestaSupporto richiesta = new RichiestaSupporto(
                "Serve aiuto con l'API", new Team("Team Alpha"), new Hackathon());

        assertFalse(adapter.confermaSlot(richiesta));
    }
}
