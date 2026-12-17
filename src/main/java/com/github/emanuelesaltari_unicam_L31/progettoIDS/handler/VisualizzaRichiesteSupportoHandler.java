package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.RichiestaSupportoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.RichiestaSupportoPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VisualizzaRichiesteSupportoHandler {

    private final HackathonPersistence hackathonPersistence;
    private final RichiestaSupportoPersistence richiestaSupportoPersistence;

    public VisualizzaRichiesteSupportoHandler(HackathonPersistence hackathonPersistence,
                                              RichiestaSupportoPersistence richiestaSupportoPersistence) {
        this.hackathonPersistence = hackathonPersistence;
        this.richiestaSupportoPersistence = richiestaSupportoPersistence;
    }

    public List<RichiestaSupportoDTO> richiediRichiesteSupporto(int idStaff, int idHackathon) {
        if (!hackathonPersistence.isStaffAssegnato(idHackathon, idStaff)) {
            return List.of();
        }

        List<RichiestaSupporto> richieste = richiestaSupportoPersistence.ottieniRichiesteSupporto(idHackathon);
        if (richieste == null || richieste.isEmpty()) {
            return List.of();
        }

        List<RichiestaSupportoDTO> risultato = new ArrayList<>();
        for (RichiestaSupporto richiesta : richieste) {
            String teamNome = richiesta.getTeam() == null
                    ? null
                    : richiesta.getTeam().getNome();
            risultato.add(new RichiestaSupportoDTO(
                    richiesta.getId(),
                    richiesta.getMessaggio(),
                    teamNome,
                    richiesta.getIdCall()));
        }
        return risultato;
    }
}
