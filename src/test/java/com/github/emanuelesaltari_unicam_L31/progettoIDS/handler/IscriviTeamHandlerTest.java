package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IIscriviTeam;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.TeamMember;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IscriviTeamHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private TeamPersistence teamPersistence;
    private IscriviTeamHandler handler;
    private Organizzatore organizzatore;
    private Hackathon hackathon;
    private Team team;
    private Utente utente;
    private TeamMember leader;

    @BeforeEach
    void setUp() {
        handler = new IscriviTeamHandler(teamPersistence, hackathonPersistence);

        organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        Giudice giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        Mentore mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaScadenzaIscrizioni(LocalDateTime.now().plusDays(1));
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);

        team = new Team("Team Alpha");
        team.setId(1);
        leader = new TeamMember();
        leader.setUtenteRiferito(utente);
        leader.compila(utente.getId(), true);
        team.aggiungiMember(leader);
        team.impostaLeader(leader);
        team.subscribe(leader);
    }

    @Test
    void iscriviTeamValidoAggiungeIlTeamAllHackathon() {
        stubIscrizioneValida();

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Team iscritto all'hackathon", esito.getMessaggio());
        assertTrue(hackathon.getTeam().contains(team));
        assertTrue(team.getHackathons().contains(hackathon));
        verify(hackathonPersistence).aggiornaHackathon(hackathon);
    }

    @Test
    void iscrizioneNonPossibileSeLoStatoNonEIscrizione() {
        hackathon.impostaStato(StatoHackathon.CORSO);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Iscrizione non possibile", esito.getMessaggio());
        assertTrue(hackathon.getTeam().isEmpty());
        verify(hackathonPersistence, never()).aggiornaHackathon(any());
    }

    @Test
    void iscrizioneNonPossibileSeLaScadenzaESuperata() {
        hackathon.impostaScadenzaIscrizioni(LocalDateTime.now().minusDays(1));
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Iscrizione non possibile", esito.getMessaggio());
        assertTrue(hackathon.getTeam().isEmpty());
        verify(hackathonPersistence, never()).aggiornaHackathon(any());
    }

    @Test
    void unTeamGiaIscrittoNonVieneDuplicato() {
        hackathon.aggiungiTeam(team);
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(true);

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Team già iscritto", esito.getMessaggio());
        assertEquals(1, hackathon.getTeam().size());
        verify(hackathonPersistence, never()).aggiornaHackathon(any());
    }

    @Test
    void hackathonInesistenteNonPermetteLIscrizione() {
        int idHackathonInesistente = hackathon.getId() + 100;
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(hackathonPersistence.ottieniHackathon(idHackathonInesistente)).thenReturn(null);

        EsitoDTO esito = handler.iscriviTeam(idHackathonInesistente, utente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Hackathon non trovato", esito.getMessaggio());
        verify(hackathonPersistence, never()).aggiornaHackathon(any());
    }

    @Test
    void utenteSenzaTeamNonPuoIscrivere() {
        when(teamPersistence.ottieniTeamMemberByUtente(999)).thenReturn(null);

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), 999);

        assertFalse(esito.isSuccesso());
        assertEquals("Utente non appartenente a un team", esito.getMessaggio());
        verifyNoInteractions(hackathonPersistence);
    }

    @Test
    void soloIlLeaderPuoIscrivereIlTeam() {
        Utente altroUtente = new Utente("Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password");
        altroUtente.setId(2);
        TeamMember nonLeader = new TeamMember();
        nonLeader.setUtenteRiferito(altroUtente);
        nonLeader.compila(altroUtente.getId(), false);
        team.aggiungiMember(nonLeader);
        team.subscribe(nonLeader);
        when(teamPersistence.ottieniTeamMemberByUtente(altroUtente.getId())).thenReturn(nonLeader);

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), altroUtente.getId());

        assertFalse(esito.isSuccesso());
        assertEquals("Solo il leader può iscrivere il team", esito.getMessaggio());
        assertTrue(hackathon.getTeam().isEmpty());
        verifyNoInteractions(hackathonPersistence);
    }

    @Test
    void notificaIMemberDopoLIscrizione() {
        stubIscrizioneValida();
        AtomicInteger notifiche = new AtomicInteger();
        team.subscribe(context -> notifiche.incrementAndGet());

        EsitoDTO esito = handler.iscriviTeam(hackathon.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertEquals(1, notifiche.get());
    }

    @Test
    void iscriveLOrganizzatoreAlTeamSoloPerIlSuoHackathon() {
        OrganizzatoreSpia organizzatoreSpia = new OrganizzatoreSpia("spia", "password");
        organizzatoreSpia.setId(10);
        Giudice altroGiudice = new Giudice("altro-giudice", "password");
        altroGiudice.setId(11);
        Mentore altroMentore = new Mentore("altro-mentore", "password");
        altroMentore.setId(12);

        Hackathon altroHackathon = new Hackathon();
        altroHackathon.setId(2);
        altroHackathon.impostaNome("Altro Hackathon");
        altroHackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        altroHackathon.impostaScadenzaIscrizioni(LocalDateTime.now().plusDays(1));
        altroHackathon.impostaStaff(organizzatoreSpia, altroGiudice, List.of(altroMentore));

        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(hackathonPersistence.ottieniHackathon(altroHackathon.getId()))
                .thenReturn(altroHackathon);
        when(teamPersistence.isTeamPartecipante(team.getId(), altroHackathon.getId()))
                .thenReturn(false);

        EsitoDTO esito = handler.iscriviTeam(altroHackathon.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        team.notifySegnalazione(altroHackathon);
        assertEquals(1, organizzatoreSpia.getSegnalazioni());

        team.notifySegnalazione(hackathon);
        assertEquals(1, organizzatoreSpia.getSegnalazioni());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubIscrizioneValida();
        IIscriviTeam boundary = new IIscriviTeam(handler);

        EsitoDTO esito = boundary.iscriviTeam(hackathon.getId(), utente.getId());

        assertTrue(esito.isSuccesso());
        assertTrue(hackathon.getTeam().contains(team));
        verify(hackathonPersistence).aggiornaHackathon(hackathon);
    }

    private void stubIscrizioneValida() {
        when(teamPersistence.ottieniTeamMemberByUtente(utente.getId())).thenReturn(leader);
        when(hackathonPersistence.ottieniHackathon(hackathon.getId())).thenReturn(hackathon);
        when(teamPersistence.isTeamPartecipante(team.getId(), hackathon.getId()))
                .thenReturn(false);
    }

    private static class OrganizzatoreSpia extends Organizzatore {

        private int segnalazioni;

        OrganizzatoreSpia(String username, String password) {
            super(username, password);
        }

        @Override
        public void update(Hackathon context) {
            segnalazioni++;
        }

        int getSegnalazioni() {
            return segnalazioni;
        }
    }
}
