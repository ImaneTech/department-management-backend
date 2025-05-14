package com.university.deptmgmt.department_management_backend.repository;
import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleRepository extends JpaRepository<ModuleEntity,Long> {

}
