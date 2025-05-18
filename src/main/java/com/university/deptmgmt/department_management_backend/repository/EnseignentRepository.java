package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.EnseignentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnseignentRepository extends JpaRepository<EnseignentEntity,Long> {
}
