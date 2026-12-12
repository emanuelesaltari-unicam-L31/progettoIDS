package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarAdapter;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.CalendarService;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IProponiCall;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProponiCallHandlerTest {

    @Mock
    private RichiestaSupportoPersistence richiestaPersistence;
    @Mock
    private TeamPersistence teamPersistence;
    private ProponiCallHandler handler;
    private Hackathon hackathon;
    private Team team;
    private RichiestaSupporto richiesta;

    @BeforeEach
    void setUp() {
        handler = new ProponiCallHandler(
                richiestaPersistence, teamPersistence, new CalendarAdapter(new CalendarService()));

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        team = new Team("Team Alpha");
        team.setId(1);

        richiesta = new RichiestaSupporto("Serve aiuto con l'API", team, hackathon);
        richiesta.setId(1);

        lenient().when(richiestaPersistence.ottieniRichiestaSupporto(richiesta.getId()))
                .thenReturn(richiesta);
        lenient().when(teamPersistence.ottieniTeam(team.getId())).thenReturn(team);
    }

    @Test
    void proponiCallValidaRegistraLaCallENotificaIlTeam() {
        EsitoDTO esito = handler.proponiCall(richiesta.getId(), "2026-12-10T15:00");

        assertTrue(esito.isSuccesso());
        assertEquals("Call proposta", esito.getMessaggio());
        assertNotNull(richiesta.getIdCall());
        verify(richiestaPersistence).aggiornaRichiestaSupporto(richiesta);
        assertTrue(team.getProposteCall().contains(richiesta));
    }

    @Test
    void slotNonDisponibileNonRegistraLaCall() {
        CalendarService servizioNonDisponibile = new CalendarService() {
            @Override
            public String bookAppointment(Object dati) {
                return null;
            }
        };
        ProponiCallHandler handlerNonDisponibile = new ProponiCallHandler(
                richiestaPersistence, teamPersistence,
                new CalendarAdapter(servizioNonDisponibile));

        EsitoDTO esito = handlerNonDisponibile.proponiCall(
                richiesta.getId(), "2026-12-10T15:00");

        assertFalse(esito.isSuccesso());
        assertEquals("Slot non disponibile", esito.getMessaggio());
        assertNull(richiesta.getIdCall());
        verify(richiestaPersistence, never()).aggiornaRichiestaSupporto(any());
        assertTrue(team.getProposteCall().isEmpty());
    }

    @Test
    void richiestaInesistenteRestituisceErrore() {
        EsitoDTO esito = handler.proponiCall(richiesta.getId() + 100, "2026-12-10T15:00");

        assertFalse(esito.isSuccesso());
        assertEquals("Richiesta di supporto non trovata", esito.getMessaggio());
        verify(richiestaPersistence, never()).aggiornaRichiestaSupporto(any());
    }

    @Test
    void slotVuotoNonEValido() {
        EsitoDTO esito = handler.proponiCall(richiesta.getId(), " ");

        assertFalse(esito.isSuccesso());
        assertEquals("Slot non valido", esito.getMessaggio());
        assertNull(richiesta.getIdCall());
        verify(richiestaPersistence, never()).aggiornaRichiestaSupporto(any());
    }

    @Test
    void slotNullNonEValido() {
        EsitoDTO esito = handler.proponiCall(richiesta.getId(), null);

        assertFalse(esito.isSuccesso());
        assertEquals("Slot non valido", esito.getMessaggio());
        assertNull(richiesta.getIdCall());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        IProponiCall boundary = new IProponiCall(handler);

        EsitoDTO esito = boundary.proponiCall(richiesta.getId(), "2026-12-10T15:00");

        assertTrue(esito.isSuccesso());
        assertNotNull(richiesta.getIdCall());
        assertTrue(team.getProposteCall().contains(richiesta));
        verify(richiestaPersistence).aggiornaRichiestaSupporto(richiesta);
    }

    @Test
    void richiesteDiHackathonDiversiSonoEntrambeProposte() {
        Hackathon altroHackathon = new Hackathon();
        altroHackathon.impostaNome("Altro Hackathon");
        RichiestaSupporto altraRichiesta = new RichiestaSupporto(
                "Altra richiesta di supporto", team, altroHackathon);
        altraRichiesta.setId(2);
        when(richiestaPersistence.ottieniRichiestaSupporto(altraRichiesta.getId()))
                .thenReturn(altraRichiesta);

        EsitoDTO prima = handler.proponiCall(richiesta.getId(), "2026-12-10T15:00");
        EsitoDTO seconda = handler.proponiCall(altraRichiesta.getId(), "2026-12-11T16:00");

        assertTrue(prima.isSuccesso());
        assertTrue(seconda.isSuccesso());
        assertEquals(2, team.getProposteCall().size());
        assertTrue(team.getProposteCall().contains(richiesta));
        assertTrue(team.getProposteCall().contains(altraRichiesta));
        verify(richiestaPersistence).aggiornaRichiestaSupporto(richiesta);
        verify(richiestaPersistence).aggiornaRichiestaSupporto(altraRichiesta);
    }
}
