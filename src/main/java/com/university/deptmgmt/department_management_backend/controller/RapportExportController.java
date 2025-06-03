package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.service.ExcelExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/export")
@RequiredArgsConstructor
public class RapportExportController {

    private final ExcelExportService excelExportService;

    @GetMapping("/bilan-global")
    public void exportBilanGlobal(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=bilan-global.xlsx");
        excelExportService.exportBilanGlobal(response.getOutputStream());
    }

    @GetMapping("/bilan-admin")
    public void exportBilanAdmin(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=bilan-admin.xlsx");
        excelExportService.exportBilanAdmin(response.getOutputStream());
    }
}
