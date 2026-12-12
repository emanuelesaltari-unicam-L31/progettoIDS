package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizzaHackathonStaffHandlerTest {

    @Mock
    private HackathonPersistence persistence;
    private VisualizzaHackathonStaffHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() {
        handler = new VisualizzaHackathonStaffHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        giudice = new Giudice("giudice", "password");
        mentore = new Mentore("mentore", "password");

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.CORSO);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
    }

    @Test
    void lOrganizzatoreVisualizzaIlProprioHackathon() {
        when(persistence.getHackathonStaff(organizzatore)).thenReturn(List.of(hackathon));

        List<HackathonDTO> risultato = handler.richiediHackathonStaff(organizzatore);

        assertEquals(1, risultato.size());
        assertEquals("Hackathon Universitario", risultato.get(0).getNome());
        assertEquals(StatoHackathon.CORSO, risultato.get(0).getStato());
        verify(persistence).getHackathonStaff(organizzatore);
    }

    @Test
    void ilGiudiceVisualizzaIlProprioHackathon() {
        when(persistence.getHackathonStaff(giudice)).thenReturn(List.of(hackathon));

        assertEquals(1, handler.richiediHackathonStaff(giudice).size());
        verify(persistence).getHackathonStaff(giudice);
    }

    @Test
    void ilMentoreVisualizzaIlProprioHackathon() {
        when(persistence.getHackathonStaff(mentore)).thenReturn(List.of(hackathon));

        assertEquals(1, handler.richiediHackathonStaff(mentore).size());
        verify(persistence).getHackathonStaff(mentore);
    }

    @Test
    void unoStaffNonAssegnatoNonVisualizzaHackathon() {
        Mentore altroMentore = new Mentore("altro-mentore", "password");
        when(persistence.getHackathonStaff(altroMentore)).thenReturn(List.of());

        assertTrue(handler.richiediHackathonStaff(altroMentore).isEmpty());
    }

    @Test
    void unoStaffNonValidoNonVisualizzaHackathon() {
        assertTrue(handler.richiediHackathonStaff(null).isEmpty());
        verifyNoInteractions(persistence);
    }
}
