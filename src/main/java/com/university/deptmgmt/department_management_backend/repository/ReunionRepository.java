package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.etat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReunionRepository extends JpaRepository<ReunionEntity, Long> {

    List<ReunionEntity> findByEtat(etat etat); // utilisation de 'etat' comme champ

    ReunionEntity findTopByOrderByDateDescHeureDesc();

}
