package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.Charge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChargeRepository extends JpaRepository<Charge, Long> {
    List<Charge> findByEnseignantId(Long enseignantId);
    List<Charge> findByCoordinateurId(Long coordinateurId);
    List<Charge> findByFiliereId(Long filiereId);
    List<Charge> findByModule_IdModule(Long idModule);

    List<Charge> findBySessionAndSemester(String session, String semester);
}