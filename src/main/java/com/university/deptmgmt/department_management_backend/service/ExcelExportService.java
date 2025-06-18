package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.User;
import java.io.IOException;
import java.io.OutputStream;

public interface ExcelExportService {
    void exportBilanGlobal(OutputStream outputStream, User currentUser, int currentYear, int previousYear) throws IOException;
    void exportBilanAdmin(OutputStream outputStream, User currentUser, int currentYear, int previousYear) throws IOException;
}
