package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;

import java.util.ArrayList;
import java.util.List;

public class FakeSottomissionePersistence implements SottomissionePersistence {

    private final List<Sottomissione> sottomissioni = new ArrayList<>();
    private int prossimoId = 1;
    private int aggiornamenti;

    @Override
    public Sottomissione ottieniSottomissione(int idSottomissione) {
        for (Sottomissione sottomissione : sottomissioni) {
            if (sottomissione.getId() == idSottomissione) {
                return sottomissione;
            }
        }
        return null;
    }

    @Override
    public List<Sottomissione> ottieniSottomissioni(int idHackathon) {
        List<Sottomissione> risultato = new ArrayList<>();
        for (Sottomissione sottomissione : sottomissioni) {
            if (sottomissione.getHackathon() != null
                    && sottomissione.getHackathon().getId() == idHackathon) {
                risultato.add(sottomissione);
            }
        }
        return risultato;
    }

    @Override
    public void aggiornaSottomissione(Sottomissione sottomissione) {
        aggiornamenti++;
    }

    public int getAggiornamenti() {
        return aggiornamenti;
    }

    public void salva(Sottomissione sottomissione) {
        if (sottomissione.getId() == 0) {
            sottomissione.setId(prossimoId++);
        }
        if (!sottomissioni.contains(sottomissione)) {
            sottomissioni.add(sottomissione);
        }
    }

    public List<Sottomissione> tutti() {
        return List.copyOf(sottomissioni);
    }
}
