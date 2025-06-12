package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.ActivityDTO;
import com.university.deptmgmt.department_management_backend.model.activity;
import com.university.deptmgmt.department_management_backend.repository.ActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;

        public List<activity> getRecentActivities() {
            return activityRepository.findTop4ByOrderByTimeDesc();
        }



    public ActivityDTO mapToDTO(activity activity) {
        ActivityDTO dto = new ActivityDTO();
        dto.setId(activity.getId());
        dto.setDescription(activity.getDescription());
        dto.setTime(activity.getTime());

        if (activity.getUser() != null) {
            dto.setUserName(activity.getUser().getUsername()); // remplace `getUsername()` selon ton modèle
        }

        if (activity.getDepartment() != null) {
            dto.setDepartmentName(activity.getDepartment().getName()); // idem, adapte selon ton modèle
        }

        return dto;
    }
    public List<activity> getAllActivities() {
        return activityRepository.findAll();
    }


}