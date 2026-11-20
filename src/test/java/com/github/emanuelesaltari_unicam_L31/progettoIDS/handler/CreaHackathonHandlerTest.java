package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreaHackathonHandlerTest {

    private FakeHackathonPersistence persistence;
    private CreaHackathonHandler handler;
    private Organizzatore organizzatore;
    private Giudice giudice;
    private Mentore mentore;
    private LocalDateTime scadenzaIscrizioni;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;

    @BeforeEach
    void setUp() {
        persistence = new FakeHackathonPersistence();
        handler = new CreaHackathonHandler(persistence);
        organizzatore = new Organizzatore("organizzatore", "password");
        giudice = new Giudice("giudice", "password");
        mentore = new Mentore("mentore", "password");
        dataInizio = LocalDateTime.of(2027, 3, 10, 9, 0);
        dataFine = dataInizio.plusDays(3);
        scadenzaIscrizioni = dataInizio.minusDays(7);
    }

    @Test
    void creaHackathonValidoSalvaHackathon() {
        EsitoDTO esito = crea("Hackathon Universitario", "Regolamento ufficiale",
                scadenzaIscrizioni, dataInizio, dataFine, "Camerino",
                1500.0, 4, organizzatore, giudice, List.of(mentore));

        assertTrue(esito.isSuccesso());
        assertEquals(1, persistence.tutti().size());

        Hackathon hackathon = persistence.tutti().get(0);
        assertEquals(StatoHackathon.ISCRIZIONE, hackathon.getStato());
        assertEquals("Hackathon Universitario", hackathon.getNome());
        assertEquals("Regolamento ufficiale", hackathon.getRegolamento());
        assertEquals(scadenzaIscrizioni, hackathon.getScadenzaIscrizioni());
        assertEquals(dataInizio, hackathon.getDataInizio());
        assertEquals(dataFine, hackathon.getDataFine());
        assertEquals("Camerino", hackathon.getLuogo());
        assertEquals(1500.0, hackathon.getPremioDenaro());
        assertEquals(4, hackathon.getMaxNumTeam());
        assertEquals(organizzatore, hackathon.getOrganizzatore());
        assertEquals(giudice, hackathon.getGiudice());
        assertTrue(hackathon.getMentori().contains(mentore));
        assertTrue(organizzatore.getHackathon().contains(hackathon));
        assertTrue(mentore.getHackathon().contains(hackathon));
    }

    @Test
    void rifiutaScadenzaIscrizioniSuccessivaAllInizio() {
        EsitoDTO esito = crea("Hackathon", "Regolamento",
                dataInizio.plusDays(1), dataInizio, dataFine, "Camerino",
                100.0, 4, organizzatore, giudice, List.of(mentore));

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    @Test
    void rifiutaInizioNonPrecedenteAllaFine() {
        EsitoDTO esito = crea("Hackathon", "Regolamento",
                scadenzaIscrizioni, dataInizio, dataInizio, "Camerino",
                100.0, 4, organizzatore, giudice, List.of(mentore));

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    @Test
    void rifiutaPremioNegativo() {
        EsitoDTO esito = crea("Hackathon", "Regolamento",
                scadenzaIscrizioni, dataInizio, dataFine, "Camerino",
                -1.0, 4, organizzatore, giudice, List.of(mentore));

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    @Test
    void rifiutaDimensioneTeamMinoreDiUno() {
        EsitoDTO esito = crea("Hackathon", "Regolamento",
                scadenzaIscrizioni, dataInizio, dataFine, "Camerino",
                100.0, 0, organizzatore, giudice, List.of(mentore));

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    @Test
    void rifiutaCampoObbligatorioMancante() {
        EsitoDTO esito = crea(" ", "Regolamento",
                scadenzaIscrizioni, dataInizio, dataFine, "Camerino",
                100.0, 4, organizzatore, giudice, List.of(mentore));

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    @Test
    void rifiutaHackathonSenzaGiudice() {
        EsitoDTO esito = crea("Hackathon", "Regolamento",
                scadenzaIscrizioni, dataInizio, dataFine, "Camerino",
                100.0, 4, organizzatore, null, List.of(mentore));

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    @Test
    void rifiutaHackathonSenzaMentori() {
        EsitoDTO esito = crea("Hackathon", "Regolamento",
                scadenzaIscrizioni, dataInizio, dataFine, "Camerino",
                100.0, 4, organizzatore, giudice, List.of());

        assertFalse(esito.isSuccesso());
        assertTrue(persistence.tutti().isEmpty());
    }

    private EsitoDTO crea(String nome,
                         String regolamento,
                         LocalDateTime scadenza,
                         LocalDateTime inizio,
                         LocalDateTime fine,
                         String luogo,
                         double premio,
                         int dimensioneTeam,
                         Organizzatore organizzatore,
                         Giudice giudice,
                         List<Mentore> mentori) {
        return handler.creaHackathon(nome, regolamento, scadenza, inizio, fine, luogo,
                premio, dimensioneTeam, organizzatore, giudice, mentori);
    }
}
