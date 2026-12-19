package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SegnalazioneTeamPersistence;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SupportoRestTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private SegnalazioneTeamPersistence segnalazioneTeamPersistence;

    @Test
    void apreUnTicketDiSupporto() throws Exception {
        mockMvc.perform(post("/api/ticket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idHackathon": 1,
                                  "messaggio": "Serve supporto",
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Richiesta di supporto creata"));
    }

    @Test
    void proponeUnaCallSullaRichiesta() throws Exception {
        mockMvc.perform(post("/api/richieste/1/call")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slot": "2026-12-20T15:00",
                                  "idMentore": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Call proposta"));
    }

    @Test
    void accettaUnaCallProposta() throws Exception {
        mockMvc.perform(post("/api/richieste/2/accetta-call")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Call accettata"));
    }

    @Test
    void rifiutaUnaCallNonAccettabile() throws Exception {
        mockMvc.perform(post("/api/richieste/1/accetta-call")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(false))
                .andExpect(jsonPath("$.messaggio").value("Call non accettabile"));
    }

    @Test
    void segnalaUnTeam() throws Exception {
        segnalazioneTeamPersistence.deleteAll();

        mockMvc.perform(post("/api/segnalazioni")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idHackathon": 1,
                                  "idTeam": 1,
                                  "motivazione": "Nuova violazione"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Segnalazione registrata"));
    }

    @Test
    void visualizzaLeRichiesteSupportoDelloStaff() throws Exception {
        mockMvc.perform(get("/api/richieste")
                        .param("idStaff", "3")
                        .param("idHackathon", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void visualizzaLeSegnalazioniDellOrganizzatore() throws Exception {
        mockMvc.perform(get("/api/segnalazioni")
                        .param("idHackathon", "1")
                        .param("idOrganizzatore", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].motivazione").value("Violazione del regolamento"));
    }

    @Test
    void organizzatoreNonCorrispondenteRiceveElencoVuoto() throws Exception {
        mockMvc.perform(get("/api/segnalazioni")
                        .param("idHackathon", "1")
                        .param("idOrganizzatore", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
