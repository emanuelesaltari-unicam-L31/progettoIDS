package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IRimuoviTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RimuoviTeamHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private TeamPersistence teamPersistence;
    @Mock
    private SottomissionePersistence sottomissionePersistence;
    private RimuoviTeamHandler handler;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        handler = new RimuoviTeamHandler(
                hackathonPersistence, teamPersistence, sottomissionePersistence);

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        team = new Team("Team Alpha");
        team.setId(2);
    }

    @Test
    void rimuoviTeamValidoRimuoveIscrizioneSottomissioniENotifica() {
        hackathon.aggiungiTeam(team);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(team);
        AtomicInteger notifiche = new AtomicInteger();
        AtomicReference<Hackathon> contesto = new AtomicReference<>();
        team.subscribe(context -> {
            notifiche.incrementAndGet();
            contesto.set(context);
        });

        EsitoDTO esito = handler.rimuoviTeam(hackathon.getId(), team.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Team rimosso dall'hackathon", esito.getMessaggio());
        assertFalse(hackathon.getTeam().contains(team));
        verify(hackathonPersistence).aggiornaHackathon(hackathon);
        verify(sottomissionePersistence).eliminaSottomissioniByTeamHackathon(
                team.getId(), hackathon.getId());
        assertEquals(1, notifiche.get());
        assertEquals(hackathon, contesto.get());
    }

    @Test
    void hackathonConclusoNonPermetteModifiche() {
        hackathon.impostaStato(StatoHackathon.CONCLUSO);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(team);

        EsitoDTO esito = handler.rimuoviTeam(hackathon.getId(), team.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Non è più possibile compiere modifiche per questo hackathon",
                esito.getMessaggio());
        verify(hackathonPersistence, never()).aggiornaHackathon(any());
        verify(sottomissionePersistence, never()).eliminaSottomissioniByTeamHackathon(
                anyInt(), anyInt());
    }

    @Test
    void teamNonIscrittoNonPuoEssereRimosso() {
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(null);

        EsitoDTO esito = handler.rimuoviTeam(hackathon.getId(), team.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Il team non è iscritto all'hackathon", esito.getMessaggio());
        verify(hackathonPersistence, never()).aggiornaHackathon(any());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void hackathonInesistenteNonPermetteModifiche() {
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(null);
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(team);

        EsitoDTO esito = handler.rimuoviTeam(hackathon.getId(), team.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Non è più possibile compiere modifiche per questo hackathon",
                esito.getMessaggio());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        hackathon.aggiungiTeam(team);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        when(teamPersistence.ottieniTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(team);
        IRimuoviTeam boundary = new IRimuoviTeam(handler);

        EsitoDTO esito = boundary.rimuoviTeam(hackathon.getId(), team.getId());

        assertTrue(esito.isSuccesso());
        verify(hackathonPersistence).aggiornaHackathon(hackathon);
        verify(sottomissionePersistence).eliminaSottomissioniByTeamHackathon(
                team.getId(), hackathon.getId());
    }
}
