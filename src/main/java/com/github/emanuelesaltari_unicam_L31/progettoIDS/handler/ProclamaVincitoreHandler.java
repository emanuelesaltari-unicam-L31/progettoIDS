package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter.PaymentGateway;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.EsitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Hackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.StatoHackathon;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.TeamPersistence;

@Service
@Transactional
public class ProclamaVincitoreHandler {

    private final HackathonPersistence hackathonPersistence;
    private final TeamPersistence teamPersistence;
    private final PaymentGateway paymentGateway;

    public ProclamaVincitoreHandler(HackathonPersistence hackathonPersistence,
                                    TeamPersistence teamPersistence,
                                    PaymentGateway paymentGateway) {
        this.hackathonPersistence = hackathonPersistence;
        this.teamPersistence = teamPersistence;
        this.paymentGateway = paymentGateway;
    }

    public EsitoDTO proclamaVincitore(int idHackathon, int idTeam) {
        Hackathon hackathon = hackathonPersistence.ottieniHackathon(idHackathon);
        Team team = teamPersistence.ottieniTeam(idTeam);

        if (team == null) {
            return new EsitoDTO(false, "Team non trovato");
        }
        if (!checkHackathonProclamabile(hackathon)) {
            return new EsitoDTO(false, "Hackathon non proclamabile");
        }

        hackathon.setTeamVincitore(team);
        hackathonPersistence.aggiornaHackathon(hackathon);

        String idPagamento = paymentGateway.erogaPremio(team, hackathon.getPremioDenaro());
        if (idPagamento == null || idPagamento.isBlank()) {
            hackathon.removeTeamVincitore();
            hackathonPersistence.aggiornaHackathon(hackathon);
            return new EsitoDTO(false, "Pagamento non riuscito");
        }

        hackathon.notifyVincitore();
        return new EsitoDTO(true, "Vincitore proclamato");
    }

    private boolean checkHackathonProclamabile(Hackathon hackathon) {
        return hackathon != null
                && hackathon.getStato() == StatoHackathon.VALUTAZIONE
                && hackathon.getTeamVincitore() == null;
    }
}
