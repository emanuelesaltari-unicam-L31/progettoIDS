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
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizzaSottomissioniHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    @Mock
    private SottomissionePersistence sottomissionePersistence;
    private VisualizzaSottomissioniHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        handler = new VisualizzaSottomissioniHandler(hackathonPersistence, sottomissionePersistence);

        organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.setId(1);
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));

        team = new Team("Team Alpha");
    }

    @Test
    void lOrganizzatoreAssegnatoVisualizzaLeSottomissioni() {
        Sottomissione sottomissione = creaSottomissione("Progetto Alpha");
        stubSottomissioniVisibili(organizzatore.getId(), List.of(sottomissione));

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                organizzatore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        SottomissioneDTO dto = risultato.get(0);
        assertEquals(1, dto.getId());
        assertEquals("Progetto Alpha", dto.getDati());
        assertEquals(0, dto.getPunteggio());
        assertNull(dto.getGiudizio());
        assertEquals("Team Alpha", dto.getTeamNome());
    }

    @Test
    void ilGiudiceAssegnatoVisualizzaLeSottomissioni() {
        stubSottomissioniVisibili(giudice.getId(), List.of(creaSottomissione("Progetto Alpha")));

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                giudice.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Progetto Alpha", risultato.get(0).getDati());
    }

    @Test
    void ilMentoreAssegnatoVisualizzaLeSottomissioni() {
        stubSottomissioniVisibili(mentore.getId(), List.of(creaSottomissione("Progetto Alpha")));

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                mentore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Progetto Alpha", risultato.get(0).getDati());
    }

    @Test
    void unoStaffNonAssegnatoNonVisualizzaLeSottomissioni() {
        Mentore altroMentore = new Mentore("altro-mentore", "password");
        altroMentore.setId(99);
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), altroMentore.getId()))
                .thenReturn(false);

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                altroMentore.getId(), hackathon.getId());

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void unHackathonDiversoNonEsponeLeSottomissioni() {
        int idAltroHackathon = hackathon.getId() + 1;
        when(hackathonPersistence.isStaffAssegnato(idAltroHackathon, organizzatore.getId()))
                .thenReturn(false);

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                organizzatore.getId(), idAltroHackathon);

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(sottomissionePersistence);
    }

    @Test
    void nessunaSottomissioneRestituisceListaVuota() {
        stubSottomissioniVisibili(organizzatore.getId(), List.of());

        assertTrue(handler.richiediSottomissioni(
                organizzatore.getId(), hackathon.getId()).isEmpty());
    }

    @Test
    void laSottomissioneValutataEsponePunteggioEGiudizio() {
        Sottomissione sottomissione = creaSottomissione("Progetto Alpha");
        sottomissione.setPunteggio(8);
        sottomissione.setGiudizio("Ottimo lavoro");
        stubSottomissioniVisibili(giudice.getId(), List.of(sottomissione));

        List<SottomissioneDTO> risultato = handler.richiediSottomissioni(
                giudice.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals(8, risultato.get(0).getPunteggio());
        assertEquals("Ottimo lavoro", risultato.get(0).getGiudizio());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        stubSottomissioniVisibili(
                organizzatore.getId(), List.of(creaSottomissione("Progetto Alpha")));
        IVisualizzaSottomissioni boundary = new IVisualizzaSottomissioni(handler);

        List<SottomissioneDTO> risultato = boundary.visualizzaSottomissioni(
                organizzatore.getId(), hackathon.getId());

        assertEquals(1, risultato.size());
        assertEquals("Progetto Alpha", risultato.get(0).getDati());
    }

    private Sottomissione creaSottomissione(String dati) {
        Sottomissione sottomissione = new Sottomissione(dati, team, hackathon);
        sottomissione.setId(1);
        return sottomissione;
    }

    private void stubSottomissioniVisibili(int idStaff, List<Sottomissione> sottomissioni) {
        when(hackathonPersistence.isStaffAssegnato(hackathon.getId(), idStaff)).thenReturn(true);
        when(sottomissionePersistence.ottieniSottomissioni(hackathon.getId()))
                .thenReturn(sottomissioni);
    }
}
