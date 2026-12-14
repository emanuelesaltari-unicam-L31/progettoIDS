package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.RichiestaSupporto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RichiestaSupportoPersistence extends JpaRepository<RichiestaSupporto, Integer> {

    default RichiestaSupporto ottieniRichiestaSupporto(int idRichiestaSupporto) {
        return findById(idRichiestaSupporto).orElse(null);
    }

    @Query("select r from RichiestaSupporto r where r.hackathon.id = ?1")
    List<RichiestaSupporto> ottieniRichiesteSupporto(int idHackathon);

    default void salvaRichiestaSupporto(RichiestaSupporto richiestaSupporto) {
        save(richiestaSupporto);
    }

    default void aggiornaRichiestaSupporto(RichiestaSupporto richiestaSupporto) {
        save(richiestaSupporto);
    }
}
