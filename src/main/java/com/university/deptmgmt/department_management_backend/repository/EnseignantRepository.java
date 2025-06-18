package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<EnseignantEntity,Long> {

    Optional<EnseignantEntity> findByEmail(String email);
    long count();
}
