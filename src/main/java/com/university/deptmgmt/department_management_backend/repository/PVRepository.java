package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.model.PV;
import com.university.deptmgmt.department_management_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PVRepository extends JpaRepository<PV, Long> {
    List<PV> findByUser(User user);
}
