package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<EnseignantEntity,Long> {

    Optional<EnseignantEntity> findByEmail(String email);
    List<EnseignantEntity> findByUser(User user);
    long count();
}
