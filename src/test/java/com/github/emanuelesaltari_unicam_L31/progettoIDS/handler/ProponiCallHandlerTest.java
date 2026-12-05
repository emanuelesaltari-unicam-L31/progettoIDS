package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarAdapter;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarService;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeRichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProponiCallHandlerTest {

    private FakeRichiestaSupportoPersistence richiestaPersistence;
    private FakeTeamPersistence teamPersistence;
    private ProponiCallHandler handler;
    private Hackathon hackathon;
    private Team team;
    private RichiestaSupporto richiesta;

    @BeforeEach
    void setUp() {
        richiestaPersistence = new FakeRichiestaSupportoPersistence();
        teamPersistence = new FakeTeamPersistence();
        handler = new ProponiCallHandler(
                richiestaPersistence, teamPersistence, new CalendarAdapter(new CalendarService()));

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        team = new Team("Team Alpha");
        teamPersistence.salva(team);

        richiesta = new RichiestaSupporto("Serve aiuto con l'API", team, hackathon);
        richiestaPersistence.salva(richiesta);
    }

    @Test
    void proponiCallValidaRegistraLaCallENotificaIlTeam() {
        EsitoDTO esito = handler.proponiCall(richiesta.getId(), "2026-12-10T15:00");

        assertTrue(esito.isSuccesso());
        assertEquals("Call proposta", esito.getMessaggio());
        assertNotNull(richiesta.getIdCall());
        assertEquals(1, richiestaPersistence.getAggiornamenti());
        assertTrue(team.getProposteCall().contains(richiesta));
    }
}
