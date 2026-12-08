package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;

import java.util.ArrayList;
import java.util.List;

public class FakeInvitoPersistence implements InvitoPersistence {

    private final List<Invito> inviti = new ArrayList<>();
    private int prossimoId = 1;

    @Override
    public void salvaInvito(Invito invito) {
        if (invito.getId() == 0) {
            invito.setId(prossimoId++);
        }
        if (!inviti.contains(invito)) {
            inviti.add(invito);
        }
    }

    @Override
    public Invito ottieniInvito(int idInvito) {
        for (Invito invito : inviti) {
            if (invito.getId() == idInvito) {
                return invito;
            }
        }
        return null;
    }

    @Override
    public List<Invito> ottieniInvitiByUtente(int idUtente) {
        List<Invito> risultato = new ArrayList<>();
        for (Invito invito : inviti) {
            if (invito.getUtente() != null && invito.getUtente().getId() == idUtente) {
                risultato.add(invito);
            }
        }
        return risultato;
    }

    @Override
    public void delete(Invito invito) {
        inviti.remove(invito);
    }

    public List<Invito> tutti() {
        return List.copyOf(inviti);
    }
}
