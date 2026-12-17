package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.SottomissioneDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.HackathonPersistence;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.SottomissionePersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VisualizzaSottomissioniHandler {

    private final HackathonPersistence hackathonPersistence;
    private final SottomissionePersistence sottomissionePersistence;

    public VisualizzaSottomissioniHandler(HackathonPersistence hackathonPersistence,
                                          SottomissionePersistence sottomissionePersistence) {
        this.hackathonPersistence = hackathonPersistence;
        this.sottomissionePersistence = sottomissionePersistence;
    }

    public List<SottomissioneDTO> richiediSottomissioni(int idStaff, int idHackathon) {
        if (!hackathonPersistence.isStaffAssegnato(idHackathon, idStaff)) {
            return List.of();
        }

        List<Sottomissione> sottomissioni = sottomissionePersistence.ottieniSottomissioni(idHackathon);
        if (sottomissioni == null || sottomissioni.isEmpty()) {
            return List.of();
        }

        List<SottomissioneDTO> risultato = new ArrayList<>();
        for (Sottomissione sottomissione : sottomissioni) {
            String teamNome = sottomissione.getTeam() == null
                    ? null
                    : sottomissione.getTeam().getNome();
            risultato.add(new SottomissioneDTO(
                    sottomissione.getId(),
                    sottomissione.getDati(),
                    sottomissione.getPunteggio(),
                    sottomissione.getGiudizio(),
                    teamNome));
        }
        return risultato;
    }
}
