package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;

import java.util.List;

public interface InvitoPersistence {

    void salvaInvito(Invito invito);

    Invito ottieniInvito(int idInvito);

    List<Invito> ottieniInvitiByUtente(int idUtente);

    void delete(Invito invito);
}
