package com.github.emanuelesaltari_unicam_L31.progettoIDS.handler;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.dto.InvitoDTO;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence.InvitoPersistence;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VisualizzaInvitiHandler {

    private final InvitoPersistence invitoPersistence;

    public VisualizzaInvitiHandler(InvitoPersistence invitoPersistence) {
        this.invitoPersistence = invitoPersistence;
    }

    public List<InvitoDTO> visualizzaInviti(int idUtente) {
        List<Invito> inviti = invitoPersistence.ottieniInvitiByUtente(idUtente);
        if (inviti == null || inviti.isEmpty()) {
            return List.of();
        }

        List<InvitoDTO> risultato = new ArrayList<>();
        for (Invito invito : inviti) {
            String teamProponente = invito.getTeam() == null
                    ? null
                    : invito.getTeam().getNome();
            risultato.add(new InvitoDTO(invito.getId(), teamProponente, invito.getData()));
        }
        return risultato;
    }
}
