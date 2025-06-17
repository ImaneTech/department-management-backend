package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;


public interface ReunionRepository extends JpaRepository<ReunionEntity, Long> {

    List<ReunionEntity> findByEtat(etat etat);

    ReunionEntity findTopByOrderByDateDescHeureDesc();
    List<ReunionEntity> findTop4ByDateGreaterThanEqualOrderByDateAscHeureAsc(LocalDate date);

    List<ReunionEntity> findByEtatOrderByDateAscHeureAsc(etat etat);

    long countByEtat(etat etat);

    List<ReunionEntity> findByUser(User user);
    
    List<ReunionEntity> findByUserAndEtatOrderByDateAscHeureAsc(User user, etat etat);
}

