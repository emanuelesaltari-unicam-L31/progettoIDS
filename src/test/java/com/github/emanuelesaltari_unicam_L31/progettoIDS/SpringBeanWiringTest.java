package com.github.emanuelesaltari_unicam_L31.progettoIDS;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SpringBeanWiringTest {

    private static final String HANDLER_PACKAGE =
            "com.github.emanuelesaltari_unicam_L31.progettoIDS.handler.";
    private static final String BOUNDARY_PACKAGE =
            "com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.";
    private static final String ADAPTER_PACKAGE =
            "com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.";

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void tuttiGliHandlerSonoBeanSpring() throws Exception {
        List<String> handlers = List.of(
                "AccettaCallHandler",
                "AccettaInvitoHandler",
                "AggiungiMentoreHandler",
                "ApriTicketHandler",
                "CreaHackathonHandler",
                "CreaTeamHandler",
                "InviaSottomissioneHandler",
                "InvitaUtenteHandler",
                "IscriviTeamHandler",
                "ModificaStatoHackathonHandler",
                "ProclamaVincitoreHandler",
                "ProponiCallHandler",
                "RimuoviTeamHandler",
                "SegnalaTeamHandler",
                "ValutaSottomissioneHandler",
                "VisualizzaHackathonHandler",
                "VisualizzaHackathonStaffHandler",
                "VisualizzaInvitiHandler",
                "VisualizzaRichiesteSupportoHandler",
                "VisualizzaSegnalazioniHandler",
                "VisualizzaSottomissioniHandler");

        for (String handler : handlers) {
            Class<?> type = Class.forName(HANDLER_PACKAGE + handler);
            assertFalse(applicationContext.getBeansOfType(type).isEmpty(), handler);
        }
    }

    @Test
    void tutteLeBoundarySonoBeanSpring() throws Exception {
        List<String> boundaries = List.of(
                "IAccettaCall",
                "IAccettaInvito",
                "IAggiungiMentore",
                "IApriTicket",
                "ICreaHackathon",
                "ICreaTeam",
                "IInviaSottomissione",
                "IInvitaUtente",
                "IIscriviTeam",
                "IModificaStatoHackathon",
                "IProclamaVincitore",
                "IProponiCall",
                "IRimuoviTeam",
                "ISegnalaTeam",
                "IValutaSottomissione",
                "IVisualizzaHackathon",
                "IVisualizzaHackathonStaff",
                "IVisualizzaInviti",
                "IVisualizzaRichiesteSupporto",
                "IVisualizzaSegnalazioni",
                "IVisualizzaSottomissioni");

        for (String boundary : boundaries) {
            Class<?> type = Class.forName(BOUNDARY_PACKAGE + boundary);
            assertFalse(applicationContext.getBeansOfType(type).isEmpty(), boundary);
            assertTrue(type.isAnnotationPresent(RestController.class), boundary);
        }
    }

    @Test
    void adapterEServiziSonoBeanSpring() throws Exception {
        List<String> adapters = List.of(
                "CalendarAdapter",
                "CalendarService",
                "PaymentAdapter",
                "PaymentService");

        for (String adapter : adapters) {
            Class<?> type = Class.forName(ADAPTER_PACKAGE + adapter);
            assertFalse(applicationContext.getBeansOfType(type).isEmpty(), adapter);
        }
    }
}
