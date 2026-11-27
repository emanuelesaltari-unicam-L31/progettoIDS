package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.PaymentAdapter;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.PaymentService;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.boundary.IProclamaVincitore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Giudice;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Mentore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Organizzatore;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeHackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.FakeTeamPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProclamaVincitoreHandlerTest {

    private FakeHackathonPersistence hackathonPersistence;
    private FakeTeamPersistence teamPersistence;
    private ProclamaVincitoreHandler handler;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        hackathonPersistence = new FakeHackathonPersistence();
        teamPersistence = new FakeTeamPersistence();
        handler = new ProclamaVincitoreHandler(
                hackathonPersistence, teamPersistence, new PaymentAdapter(new PaymentService()));

        Organizzatore organizzatore = new Organizzatore("organizzatore", "password");
        organizzatore.setId(1);
        Giudice giudice = new Giudice("giudice", "password");
        giudice.setId(2);
        Mentore mentore = new Mentore("mentore", "password");
        mentore.setId(3);

        hackathon = new Hackathon();
        hackathon.impostaNome("Hackathon Universitario");
        hackathon.impostaStato(StatoHackathon.VALUTAZIONE);
        hackathon.impostaStaff(organizzatore, giudice, List.of(mentore));
        hackathon.impostaPremio(1500.0);
        hackathonPersistence.salvaHackathon(hackathon);

        team = new Team("Team Alpha");
        team.setCoordinatePagamento("IT60X0542811101000000123456");
        teamPersistence.salva(team);
    }

    @Test
    void proclamaVincitoreValidoAssegnaTeamEPagaPremio() {
        EsitoDTO esito = handler.proclamaVincitore(hackathon.getId(), team.getId());

        assertTrue(esito.isSuccesso());
        assertEquals("Vincitore proclamato", esito.getMessaggio());
        assertEquals(team, hackathon.getTeamVincitore());
        assertEquals(1, hackathonPersistence.getAggiornamenti());
    }

    @Test
    void laBoundaryDelegaAllHandler() {
        IProclamaVincitore boundary = new IProclamaVincitore(handler);

        EsitoDTO esito = boundary.proclamaVincitore(hackathon.getId(), team.getId());

        assertTrue(esito.isSuccesso());
        assertEquals(team, hackathon.getTeamVincitore());
    }
}
