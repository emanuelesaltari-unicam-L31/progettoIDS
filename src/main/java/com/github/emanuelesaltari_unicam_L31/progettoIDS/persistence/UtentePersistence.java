package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtentePersistence extends JpaRepository<Utente, Integer> {

    default Utente ottieniUtente(int idUtente) {
        return findById(idUtente).orElse(null);
    }
}
