package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IVisualizzaHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.HackathonDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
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
class VisualizzaHackathonHandlerTest {

    @Mock
    private HackathonPersistence hackathonPersistence;
    private VisualizzaHackathonHandler handler;
    private Hackathon hackathon;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;

    @BeforeEach
    void setUp() {
        handler = new VisualizzaHackathonHandler(hackathonPersistence);
        dataInizio = LocalDateTime.of(2027, 3, 10, 9, 0);
        dataFine = dataInizio.plusDays(3);
        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.ISCRIZIONE);
        hackathon.impostaInizioFine(dataInizio, dataFine);
        hackathon.impostaLuogo("Camerino");
    }

    @Test
    void visualizzaHackathonRestituisceLeInformazioniPubbliche() {
        when(hackathonPersistence.ottieniTuttiHackathon()).thenReturn(List.of(hackathon));

        List<HackathonDTO> risultato = handler.visualizzaHackathon();

        assertEquals(1, risultato.size());
        HackathonDTO dto = risultato.get(0);
        assertEquals("Hackathon Universitario", dto.getNome());
        assertEquals(StatoHackathon.ISCRIZIONE, dto.getStato());
        assertEquals(dataInizio, dto.getDataInizio());
        assertEquals(dataFine, dto.getDataFine());
        assertEquals("Camerino", dto.getLuogo());
        verify(hackathonPersistence).ottieniTuttiHackathon();
    }

    @Test
    void listaVuotaRestituisceElencoVuoto() {
        when(hackathonPersistence.ottieniTuttiHackathon()).thenReturn(List.of());

        assertTrue(handler.visualizzaHackathon().isEmpty());
    }

    @Test
    void listaNullRestituisceElencoVuoto() {
        when(hackathonPersistence.ottieniTuttiHackathon()).thenReturn(null);

        assertTrue(handler.visualizzaHackathon().isEmpty());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        when(hackathonPersistence.ottieniTuttiHackathon()).thenReturn(List.of(hackathon));
        IVisualizzaHackathon boundary = new IVisualizzaHackathon(handler);

        List<HackathonDTO> risultato = boundary.visualizzaHackathon();

        assertEquals(1, risultato.size());
        assertEquals("Hackathon Universitario", risultato.get(0).getNome());
    }
}
