package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisualizzaHackathonStaffHandlerTest {

    private VisualizzaHackathonStaffHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;

    @BeforeEach
    void setUp() {
        FakeHackathonPersistence persistence = new FakeHackathonPersistence();
        handler = new VisualizzaHackathonStaffHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        giudice = new Giudice("giudice", "password");
        mentore = new Mentore("mentore", "password");

        Hackathon hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        persistence.salvaHackathon(hackathon);
    }

    @Test
    void lOrganizzatoreVisualizzaIlProprioHackathon() {
        List<HackathonDTO> risultato = handler.richiediHackathonStaff(organizzatore);

        assertEquals(1, risultato.size());
        assertEquals("Hackathon Universitario", risultato.get(0).getNome());
        assertEquals(StatoHackathon.CORSO, risultato.get(0).getStato());
    }

    @Test
    void ilGiudiceVisualizzaIlProprioHackathon() {
        assertEquals(1, handler.richiediHackathonStaff(giudice).size());
    }

    @Test
    void ilMentoreVisualizzaIlProprioHackathon() {
        assertEquals(1, handler.richiediHackathonStaff(mentore).size());
    }

    @Test
    void unoStaffNonAssegnatoNonVisualizzaHackathon() {
        Mentore altroMentore = new Mentore("altro-mentore", "password");

        assertTrue(handler.richiediHackathonStaff(altroMentore).isEmpty());
    }

    @Test
    void unoStaffNonValidoNonVisualizzaHackathon() {
        assertTrue(handler.richiediHackathonStaff(null).isEmpty());
    }
}
