package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Departement, Long> {
    Optional<Departement> findByName(String name);
}
