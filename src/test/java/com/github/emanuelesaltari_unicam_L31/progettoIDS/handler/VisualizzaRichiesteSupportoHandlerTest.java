package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IVisualizzaRichiesteSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.RichiestaSupportoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizzaRichiesteSupportoHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private RichiestaSupportoPersistence richiestaSupportoPersistence;
    private VisualizzaRichiesteSupportoHandler handler;
    private Organizzatore organizzatore;
    private Mentore mentore;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        handler = new VisualizzaRichiesteSupportoHandler(
                hackathonPersistence, richiestaSupportoPersistence);

        organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        Giudice giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));

        team = new Team("Team Alpha");
    }

    @Test
    void ilMentoreAssegnatoVisualizzaLeRichiesteSupporto() {
        RichiestaSupporto richiesta = creaRichiesta(1, "Serve aiuto con l'API");
        richiesta.setIdCall("CALL-1");
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), mentore.getId()))
                .thenReturn(true);
        when(richiestaSupportoPersistence.ottieniRichiesteSupporto(hackathon.getId()))
                .thenReturn(List.of(richiesta));

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        RichiestaSupportoDTO dto = risultato.get(0);
        assertEquals(1, dto.getId());
        assertEquals("Serve aiuto con l'API", dto.getMessaggio());
        assertEquals("Team Alpha", dto.getTeamNome());
        assertEquals("CALL-1", dto.getIdCall());
    }

    @Test
    void loStaffNonAssegnatoNonVisualizzaLeRichieste() {
        Mentore altroMentore = new Mentore("altro-mentore", "password");
        altroMentore.setId(99);
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), altroMentore.getId()))
                .thenReturn(false);

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                altroMentore.getId(), hackathon.getId());

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(richiestaSupportoPersistence);
    }

    @Test
    void unHackathonDiversoNonEsponeLeRichieste() {
        int idAltroHackathon = hackathon.getId() + 100;
        when(hackathonPersistence.isStaffAssegnato(idAltroHackathon, mentore.getId()))
                .thenReturn(false);

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), idAltroHackathon);

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(richiestaSupportoPersistence);
    }

    @Test
    void nessunaRichiestaRestituisceListaVuota() {
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), mentore.getId()))
                .thenReturn(true);
        when(richiestaSupportoPersistence.ottieniRichiesteSupporto(hackathon.getId()))
                .thenReturn(List.of());

        assertTrue(handler.richiediRichiesteSupporto(mentore.getId(), hackathon.getId()).isEmpty());
    }

    @Test
    void leRichiesteDiAltriHackathonNonSonoVisibili() {
        RichiestaSupporto richiestaCorrente = creaRichiesta(
                2, "Richiesta dell'hackathon corrente");
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), mentore.getId()))
                .thenReturn(true);
        when(richiestaSupportoPersistence.ottieniRichiesteSupporto(hackathon.getId()))
                .thenReturn(List.of(richiestaCorrente));

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Richiesta dell'hackathon corrente", risultato.get(0).getMessaggio());
        verify(richiestaSupportoPersistence).ottieniRichiesteSupporto(hackathon.getId());
    }

    @Test
    void laRichiestaSenzaCallHaIdCallNull() {
        RichiestaSupporto richiesta = creaRichiesta(1, "Serve aiuto con l'API");
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), mentore.getId()))
                .thenReturn(true);
        when(richiestaSupportoPersistence.ottieniRichiesteSupporto(hackathon.getId()))
                .thenReturn(List.of(richiesta));

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertNull(risultato.get(0).getIdCall());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        RichiestaSupporto richiesta = creaRichiesta(1, "Serve aiuto con l'API");
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), mentore.getId()))
                .thenReturn(true);
        when(richiestaSupportoPersistence.ottieniRichiesteSupporto(hackathon.getId()))
                .thenReturn(List.of(richiesta));
        IVisualizzaRichiesteSupporto boundary = new IVisualizzaRichiesteSupporto(handler);

        List<RichiestaSupportoDTO> risultato = boundary.visualizzaRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Serve aiuto con l'API", risultato.get(0).getMessaggio());
    }

    private RichiestaSupporto creaRichiesta(int id, String messaggio) {
        RichiestaSupporto richiesta = new RichiestaSupporto(messaggio, team, hackathon);
        richiesta.setId(id);
        return richiesta;
    }
}
