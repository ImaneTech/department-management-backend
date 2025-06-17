package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FiliereRepository extends JpaRepository<FiliereEntity, Long> {
    Optional<FiliereEntity> findByNom(String nom);
    long count();
    List<FiliereEntity> findByUser(User user);
}
