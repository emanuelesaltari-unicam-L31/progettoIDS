package com.github.emanuelesaltari_unicam_L31.progettoIDS.persistence;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffPersistence extends JpaRepository<Staff, Integer> {

    default Staff ottieniStaff(int idStaff) {
        return findById(idStaff).orElse(null);
    }
}
