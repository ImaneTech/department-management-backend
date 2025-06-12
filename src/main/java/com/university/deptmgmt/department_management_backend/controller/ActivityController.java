package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.dto.ActivityDTO;
import com.university.deptmgmt.department_management_backend.model.activity;
import com.university.deptmgmt.department_management_backend.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping("/recent")
    public ResponseEntity<List<ActivityDTO>> getRecentActivities() {
        List<activity> activities = activityService.getRecentActivities();
        List<ActivityDTO> dtos = activities.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/all")
    public List<ActivityDTO> getAllActivities() {
        List<activity> activities = activityService.getAllActivities();
        return activities.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ActivityDTO mapToDTO(activity activity) {
        ActivityDTO dto = new ActivityDTO();
        dto.setId(activity.getId());
        dto.setDescription(activity.getDescription());
        dto.setTime(activity.getTime());

        if (activity.getUser() != null) {
            dto.setUserName(activity.getUser().getUsername()); // adapte selon ton modèle
        }

        if (activity.getDepartment() != null) {
            dto.setDepartmentName(activity.getDepartment().getName()); // idem
        }

        return dto;
    }
}
