package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.ExcelExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/export")
@RequiredArgsConstructor
public class RapportExportController {

    private final ExcelExportService excelExportService;

    @GetMapping("/bilan-global")
    public void exportBilanGlobal(
            HttpServletResponse response,
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "2024") int currentYear,
            @RequestParam(defaultValue = "2023") int previousYear) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=bilan-global.xlsx");
        excelExportService.exportBilanGlobal(response.getOutputStream(), currentUser, currentYear, previousYear);
    }

    @GetMapping("/bilan-admin")
    public void exportBilanAdmin(
            HttpServletResponse response,
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "2024") int currentYear,
            @RequestParam(defaultValue = "2023") int previousYear) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=bilan-admin.xlsx");
        excelExportService.exportBilanAdmin(response.getOutputStream(), currentUser, currentYear, previousYear);
    }
}
