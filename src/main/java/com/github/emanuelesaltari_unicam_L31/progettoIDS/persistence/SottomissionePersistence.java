package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Sottomissione;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SottomissionePersistence extends JpaRepository<Sottomissione, Integer> {

    default Sottomissione ottieniSottomissione(int idSottomissione) {
        return findById(idSottomissione).orElse(null);
    }

    @Query("select s from Sottomissione s where s.hackathon.id = ?1")
    List<Sottomissione> ottieniSottomissioni(int idHackathon);

    @Query("select s from Sottomissione s where s.team.id = ?1 and s.hackathon.id = ?2")
    Sottomissione ottieniSottomissioneByTeamHackathon(int idTeam, int idHackathon);

    default void salvaSottomissione(Sottomissione sottomissione) {
        save(sottomissione);
    }

    default void aggiornaSottomissione(Sottomissione sottomissione) {
        save(sottomissione);
    }

    @Modifying
    @Transactional
    @Query("delete from Sottomissione s where s.team.id = ?1 and s.hackathon.id = ?2")
    void eliminaSottomissioniByTeamHackathon(int idTeam, int idHackathon);
}
