package com.university.deptmgmt.department_management_backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.university.deptmgmt.department_management_backend.model.activity;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface ActivityRepository extends JpaRepository<activity, Long> {
    List<activity> findTop4ByOrderByTimeDesc();
}