package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;

import java.util.List;

public interface SottomissionePersistence {

    Sottomissione ottieniSottomissione(int idSottomissione);

    List<Sottomissione> ottieniSottomissioni(int idHackathon);

    Sottomissione ottieniSottomissioneByTeamHackathon(int idTeam, int idHackathon);

    void salvaSottomissione(Sottomissione sottomissione);

    void aggiornaSottomissione(Sottomissione sottomissione);
}
