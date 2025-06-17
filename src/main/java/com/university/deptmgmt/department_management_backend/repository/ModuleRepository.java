package com.university.deptmgmt.department_management_backend.repository;
import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModuleRepository extends JpaRepository<ModuleEntity,Long> {

    Optional<ModuleEntity> findByIntitule(String intitule);
    List<ModuleEntity> findByUser(User user);
}
