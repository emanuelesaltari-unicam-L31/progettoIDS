package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;

import java.util.ArrayList;
import java.util.List;

public class FakeRichiestaSupportoPersistence implements RichiestaSupportoPersistence {

    private final List<RichiestaSupporto> richieste = new ArrayList<>();
    private int prossimoId = 1;
    private int aggiornamenti;

    @Override
    public RichiestaSupporto ottieniRichiestaSupporto(int idRichiestaSupporto) {
        for (RichiestaSupporto richiesta : richieste) {
            if (richiesta.getId() == idRichiestaSupporto) {
                return richiesta;
            }
        }
        return null;
    }

    @Override
    public List<RichiestaSupporto> ottieniRichiesteSupporto(int idHackathon) {
        List<RichiestaSupporto> risultato = new ArrayList<>();
        for (RichiestaSupporto richiesta : richieste) {
            if (richiesta.getHackathon() != null
                    && richiesta.getHackathon().getId() == idHackathon) {
                risultato.add(richiesta);
            }
        }
        return risultato;
    }

    @Override
    public void aggiornaRichiestaSupporto(RichiestaSupporto richiestaSupporto) {
        aggiornamenti++;
    }

    public int getAggiornamenti() {
        return aggiornamenti;
    }

    public void salva(RichiestaSupporto richiestaSupporto) {
        if (richiestaSupporto.getId() == 0) {
            richiestaSupporto.setId(prossimoId++);
        }
        if (!richieste.contains(richiestaSupporto)) {
            richieste.add(richiestaSupporto);
        }
    }

    public List<RichiestaSupporto> tutti() {
        return List.copyOf(richieste);
    }
}
