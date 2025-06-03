package com.university.deptmgmt.department_management_backend.service;


import java.io.IOException;
import java.io.OutputStream;

public interface ExcelExportService {
    void exportBilanGlobal(OutputStream outputStream) throws IOException;
    void exportBilanAdmin(OutputStream outputStream) throws IOException;
}
