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
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeRichiestaSupportoPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisualizzaRichiesteSupportoHandlerTest {

    private FakeHackathonPersistence hackathonPersistence;
    private FakeRichiestaSupportoPersistence richiestaSupportoPersistence;
    private VisualizzaRichiesteSupportoHandler handler;
    private Organizzatore organizzatore;
    private Mentore mentore;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        hackathonPersistence = new FakeHackathonPersistence();
        richiestaSupportoPersistence = new FakeRichiestaSupportoPersistence();
        handler = new VisualizzaRichiesteSupportoHandler(
                hackathonPersistence, richiestaSupportoPersistence);

        organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        Giudice giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        hackathonPersistence.salvaHackathon(hackathon);

        team = new Team("Team Alpha");
    }

    @Test
    void ilMentoreAssegnatoVisualizzaLeRichiesteSupporto() {
        RichiestaSupporto richiesta = new RichiestaSupporto("Serve aiuto con l'API", team, hackathon);
        richiesta.setIdCall("CALL-1");
        richiestaSupportoPersistence.salva(richiesta);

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
        richiestaSupportoPersistence.salva(
                new RichiestaSupporto("Serve aiuto con l'API", team, hackathon));
        Mentore altroMentore = new Mentore("altro-mentore", "password");
        altroMentore.setId(99);

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                altroMentore.getId(), hackathon.getId());

        assertTrue(risultato.isEmpty());
    }

    @Test
    void unHackathonDiversoNonEsponeLeRichieste() {
        richiestaSupportoPersistence.salva(
                new RichiestaSupporto("Serve aiuto con l'API", team, hackathon));

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), hackathon.getId() + 100);

        assertTrue(risultato.isEmpty());
    }

    @Test
    void nessunaRichiestaRestituisceListaVuota() {
        assertTrue(handler.richiediRichiesteSupporto(mentore.getId(), hackathon.getId()).isEmpty());
    }

    @Test
    void leRichiesteDiAltriHackathonNonSonoVisibili() {
        Hackathon altroHackathon = new Hackathon();
        altroHackathon.impostaNome("Altro Hackathon");
        altroHackathon.impostaStato(StatoHackathon.CORSO);
        altroHackathon.impostaStaff(organizzatore, new Giudice("altro-giudice", "password"),
                List.of(mentore));
        hackathonPersistence.salvaHackathon(altroHackathon);

        richiestaSupportoPersistence.salva(
                new RichiestaSupporto("Richiesta dell'altro hackathon", team, altroHackathon));
        richiestaSupportoPersistence.salva(
                new RichiestaSupporto("Richiesta dell'hackathon corrente", team, hackathon));

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Richiesta dell'hackathon corrente", risultato.get(0).getMessaggio());
    }

    @Test
    void laRichiestaSenzaCallHaIdCallNull() {
        richiestaSupportoPersistence.salva(
                new RichiestaSupporto("Serve aiuto con l'API", team, hackathon));

        List<RichiestaSupportoDTO> risultato = handler.richiediRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertNull(risultato.get(0).getIdCall());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        richiestaSupportoPersistence.salva(
                new RichiestaSupporto("Serve aiuto con l'API", team, hackathon));
        IVisualizzaRichiesteSupporto boundary = new IVisualizzaRichiesteSupporto(handler);

        List<RichiestaSupportoDTO> risultato = boundary.visualizzaRichiesteSupporto(
                mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Serve aiuto con l'API", risultato.get(0).getMessaggio());
    }
}
