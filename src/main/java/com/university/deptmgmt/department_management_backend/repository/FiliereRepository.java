package com.university.deptmgmt.department_management_backend.repository;
import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FiliereRepository extends JpaRepository<FiliereEntity, Long> {
    Optional<FiliereEntity> findByNom(String nom);
    long count();
}
