package com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary;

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
class TeamRestTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creaUnNuovoTeam() throws Exception {
        mockMvc.perform(post("/api/team")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Team Beta",
                                  "descrizione": "Secondo team",
                                  "coordinatePagamento": "IT60X0542811101000000123456",
                                  "idUtente": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Team creato"));
    }

    @Test
    void nonCreaUnTeamPerUnUtenteGiaInUnTeam() throws Exception {
        mockMvc.perform(post("/api/team")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Team Beta",
                                  "descrizione": "Secondo team",
                                  "coordinatePagamento": "IT60X0542811101000000123456",
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(false))
                .andExpect(jsonPath("$.messaggio").value("Utente già in un team"));
    }

    @Test
    void invitaUnUtenteNelTeam() throws Exception {
        mockMvc.perform(post("/api/inviti")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUtenteDestinatario": 2,
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Invito inviato"));
    }

    @Test
    void visualizzaGliInvitiDiUnUtente() throws Exception {
        mockMvc.perform(get("/api/inviti/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].teamProponente").value("Team Alpha"));

        mockMvc.perform(get("/api/inviti/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void accettaUnInvitoValido() throws Exception {
        mockMvc.perform(post("/api/inviti/1/accetta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUtente": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Adesione al team confermata"));
    }

    @Test
    void nonAccettaUnInvitoDiUnAltroUtente() throws Exception {
        mockMvc.perform(post("/api/inviti/1/accetta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(false))
                .andExpect(jsonPath("$.messaggio").value("Invito non valido per l'utente"));
    }

    @Test
    void iscriveIlTeamAUnHackathonInIscrizione() throws Exception {
        mockMvc.perform(post("/api/team/iscrizione")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idHackathon": 2,
                                  "idUtente": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Team iscritto all'hackathon"));
    }

    @Test
    void rimuoveIlTeamDaUnHackathon() throws Exception {
        mockMvc.perform(post("/api/team/rimozione")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "idHackathon": 1,
                                  "idTeam": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.successo").value(true))
                .andExpect(jsonPath("$.messaggio").value("Team rimosso dall'hackathon"));
    }
}
