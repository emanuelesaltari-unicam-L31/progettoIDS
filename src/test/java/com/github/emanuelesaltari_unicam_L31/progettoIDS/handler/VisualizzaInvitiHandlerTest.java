package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IVisualizzaInviti;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.InvitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisualizzaInvitiHandlerTest {

    @Mock
    private InvitoPersistence invitoPersistence;
    private VisualizzaInvitiHandler handler;
    private Utente utente;
    private Team team;

    @BeforeEach
    void setUp() {
        handler = new VisualizzaInvitiHandler(invitoPersistence);

        utente = new Utente("Mario", "Rossi", LocalDateTime.of(2000, 1, 1, 0, 0),
                "mario.rossi@test.it", "password");
        utente.setId(1);
        team = new Team("Team Alpha");
    }

    @Test
    void visualizzaGliInvitiDellUtente() {
        Invito invito = new Invito();
        invito.compila(team, utente);
        invito.setId(1);
        when(invitoPersistence.ottieniInvitiByUtente(utente.getId()))
                .thenReturn(List.of(invito));

        List<InvitoDTO> risultato = handler.visualizzaInviti(utente.getId());

        assertEquals(1, risultato.size());
        InvitoDTO dto = risultato.get(0);
        assertEquals(invito.getId(), dto.getId());
        assertEquals("Team Alpha", dto.getTeamProponente());
        assertEquals(invito.getData(), dto.getData());
    }

    @Test
    void nessunInvitoRestituisceListaVuota() {
        when(invitoPersistence.ottieniInvitiByUtente(utente.getId())).thenReturn(List.of());

        assertTrue(handler.visualizzaInviti(utente.getId()).isEmpty());
    }

    @Test
    void gliInvitiDiAltriUtentiNonSonoVisibili() {
        Utente altroUtente = new Utente("Luigi", "Verdi", LocalDateTime.of(2001, 2, 2, 0, 0),
                "luigi.verdi@test.it", "password");
        altroUtente.setId(2);
        Invito invitoAltro = new Invito();
        invitoAltro.compila(new Team("Team Beta"), altroUtente);
        invitoAltro.setId(2);
        Invito invitoUtente = new Invito();
        invitoUtente.compila(team, utente);
        invitoUtente.setId(1);
        when(invitoPersistence.ottieniInvitiByUtente(utente.getId()))
                .thenReturn(List.of(invitoUtente));

        List<InvitoDTO> risultato = handler.visualizzaInviti(utente.getId());

        assertEquals(1, risultato.size());
        assertEquals("Team Alpha", risultato.get(0).getTeamProponente());
        verify(invitoPersistence).ottieniInvitiByUtente(utente.getId());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        Invito invito = new Invito();
        invito.compila(team, utente);
        invito.setId(1);
        when(invitoPersistence.ottieniInvitiByUtente(utente.getId()))
                .thenReturn(List.of(invito));
        IVisualizzaInviti boundary = new IVisualizzaInviti(handler);

        List<InvitoDTO> risultato = boundary.visualizzaInviti(utente.getId());

        assertEquals(1, risultato.size());
        assertEquals("Team Alpha", risultato.get(0).getTeamProponente());
    }
}
