package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IVisualizzaSottomissioni;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SottomissioneDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeSottomissionePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisualizzaSottomissioniHandlerTest {

    private FakeHackathonPersistence hackathonPersistence;
    private FakeSottomissionePersistence sottomissionePersistence;
    private VisualizzaSottomissioniHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        hackathonPersistence = new FakeHackathonPersistence();
        sottomissionePersistence = new FakeSottomissionePersistence();
        handler = new VisualizzaSottomissioniHandler(hackathonPersistence, sottomissionePersistence);

        organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        hackathonPersistence.salvaHackathon(hackathon);

        team = new Team("Team Alpha");
    }

    @Test
    void lOrganizzatoreAssegnatoVisualizzaLeSottomissioni() {
        salvaSottomissione("Progetto Alpha");

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(organizzatore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        SottomissioneDTO sottomissione = risultato.get(0);
        assertEquals(1, sottomissione.getId());
        assertEquals("Progetto Alpha", sottomissione.getDati());
        assertEquals(0, sottomissione.getPunteggio());
        assertNull(sottomissione.getGiudizio());
        assertEquals("Team Alpha", sottomissione.getTeamNome());
    }

    @Test
    void ilGiudiceAssegnatoVisualizzaLeSottomissioni() {
        salvaSottomissione("Progetto Alpha");

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(giudice.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Progetto Alpha", risultato.get(0).getDati());
    }

    @Test
    void ilMentoreAssegnatoVisualizzaLeSottomissioni() {
        salvaSottomissione("Progetto Alpha");

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Progetto Alpha", risultato.get(0).getDati());
    }

    @Test
    void unoStaffNonAssegnatoNonVisualizzaLeSottomissioni() {
        salvaSottomissione("Progetto Alpha");
        Mentore altroMentore = new Mentore("altro-mentore", "password");
        altroMentore.setId(99);

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                altroMentore.getId(), hackathon.getId());

        assertTrue(risultato.isEmpty());
    }

    @Test
    void unHackathonDiversoNonEsponeLeSottomissioni() {
        salvaSottomissione("Progetto Alpha");

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                organizzatore.getId(), hackathon.getId() + 1);

        assertTrue(risultato.isEmpty());
    }

    @Test
    void nessunaSottomissioneRestituisceListaVuota() {
        assertTrue(handler.richiediSottomissioni(organizzatore.getId(), hackathon.getId()).isEmpty());
    }

    @Test
    void laSottomissioneValutataEsponePunteggioEGiudizio() {
        Sottomissione sottomissione = new Sottomissione("Progetto Alpha", team, hackathon);
        sottomissione.setPunteggio(8);
        sottomissione.setGiudizio("Ottimo lavoro");
        sottomissionePersistence.salva(sottomissione);

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                giudice.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals(8, risultato.get(0).getPunteggio());
        assertEquals("Ottimo lavoro", risultato.get(0).getGiudizio());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        salvaSottomissione("Progetto Alpha");
        IVisualizzaSottomissioni boundary = new IVisualizzaSottomissioni(handler);

        List<SottomissioneDTO> risultato = boundary.visualizzaSottomissioni(
                organizzatore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Progetto Alpha", risultato.get(0).getDati());
    }

    private void salvaSottomissione(String dati) {
        sottomissionePersistence.salva(new Sottomissione(dati, team, hackathon));
    }
}
