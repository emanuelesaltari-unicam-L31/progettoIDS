package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.StaffPersistence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HackathonRestTest {

    private static final String CREA_HACKATHON_JSON = """
            {
              "nome": "Nuovo Hackathon",
              "regolamento": "Regolamento ufficiale",
              "scadenzaIscrizioni": "2027-03-01T09:00:00",
              "dataInizio": "2027-03-10T09:00:00",
              "dataFine": "2027-03-13T09:00:00",
              "luogo": "Camerino",
              "premioDenaro": 1500.0,
              "dimensioneTeam": 4,
              "idOrganizzatore": 1,
              "idGiudice": 2,
              "idMentori": [3]
            }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private StaffPersistence staffPersistence;
    @Autowired
    private HackathonPersistence hackathonPersistence;

    @Test
    void visualizzaTuttiGliHackathon() throws Exception {
        mockMvc.perform(get("/api/hackathon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome").exists());
    }

    @Test
    void creaUnNuovoHackathon() throws Exception {
        mockMvc.perform(post("/api/hackathon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREA_HACKATHON_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Hackathon creato"));

        org.junit.jupiter.api.Assertions.assertEquals(
                3, hackathonPersistence.ottieniTuttiHackathon().size());
    }

    @Test
    void creaHackathonConOrganizzatoreNonValidoRestituisceBadRequest() throws Exception {
        String json = CREA_HACKATHON_JSON.replace("\"idOrganizzatore\": 1", "\"idOrganizzatore\": 2");

        mockMvc.perform(post("/api/hackathon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.successo").value(false))
                .andExpect(jsonPath("$.messaggio").value("Organizzatore non trovato"));
    }

    @Test
    void visualizzaHackathonDelloStaff() throws Exception {
        mockMvc.perform(get("/api/hackathon/staff/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void visualizzaHackathonPerOrganizzatore() throws Exception {
        mockMvc.perform(get("/api/hackathon/organizzatore/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/hackathon/mentori/organizzatore/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void calcolaLoStatoSuccessivo() throws Exception {
        mockMvc.perform(get("/api/hackathon/1/stato-successivo"))
                .andExpect(status().isOk())
                .andExpect(content().string("\"VALUTAZIONE\""));
    }

    @Test
    void avanzaLoStatoDellHackathon() throws Exception {
        mockMvc.perform(post("/api/hackathon/1/avanza"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Stato dell'hackathon aggiornato"));
    }

    @Test
    void visualizzaEAggiungeMentori() throws Exception {
        mockMvc.perform(get("/api/hackathon/1/mentori"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].username").value("mentore"));

        Mentore nuovoMentore = staffPersistence.save(new Mentore("nuovo-mentore", "password"));
        String body = objectMapper.writeValueAsString(
                Map.of("idMentori", List.of(nuovoMentore.getId())));

        mockMvc.perform(post("/api/hackathon/1/mentori")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Mentori aggiunti all'hackathon"));
    }

    @Test
    void proclamaVincitoreRestituisceEsitoNonValidoSeStatoNonAmmesso() throws Exception {
        mockMvc.perform(post("/api/hackathon/1/vincitore/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(false))
                .andExpect(jsonPath("$.messaggio").value("Hackathon non proclamabile"));
    }
}
