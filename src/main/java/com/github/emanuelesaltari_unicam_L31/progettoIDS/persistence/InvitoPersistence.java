package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Invito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InvitoPersistence extends JpaRepository<Invito, Integer> {

    default void salvaInvito(Invito invito) {
        save(invito);
    }

    default Invito ottieniInvito(int idInvito) {
        return findById(idInvito).orElse(null);
    }

    @Query("select i from Invito i where i.utente.id = ?1")
    List<Invito> ottieniInvitiByUtente(int idUtente);

    @Override
    void delete(Invito invito);
}
