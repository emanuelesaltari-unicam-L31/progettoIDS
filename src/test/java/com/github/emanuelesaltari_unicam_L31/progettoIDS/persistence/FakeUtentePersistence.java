package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;

import java.util.ArrayList;
import java.util.List;

public class FakeUtentePersistence implements UtentePersistence {

    private final List<Utente> utenti = new ArrayList<>();
    private int prossimoId = 1;

    @Override
    public Utente ottieniUtente(int idUtente) {
        for (Utente utente : utenti) {
            if (utente.getId() == idUtente) {
                return utente;
            }
        }
        return null;
    }

    public void salva(Utente utente) {
        if (utente.getId() == 0) {
            utente.setId(prossimoId++);
        }
        if (!utenti.contains(utente)) {
            utenti.add(utente);
        }
    }

    public List<Utente> tutti() {
        return List.copyOf(utenti);
    }
}
