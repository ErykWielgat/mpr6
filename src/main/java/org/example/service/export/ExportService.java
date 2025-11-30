package org.example.service.export;

import org.example.model.base.Employee;
import java.util.List;

public class ExportService {
    private final EmployeeSource employeeSource;
    private final EmployeeFormatter formatter;
    private final FileSystem fileSystem;

    public ExportService(EmployeeSource employeeSource, EmployeeFormatter formatter, FileSystem fileSystem) {
        this.employeeSource = employeeSource;
        this.formatter = formatter;
        this.fileSystem = fileSystem;
    }

    public void exportData(String filePath) {
        List<Employee> employees = employeeSource.getAllEmployees();
        String content = formatter.formatData(employees);

        try {
            // Próba 1
            fileSystem.write(filePath, content);
        } catch (Exception e) {
            System.out.println("Błąd zapisu: " + e.getMessage() + ". Ponawiam próbę...");
            // Próba 2 (Retry logic)
            fileSystem.write(filePath, content);
        }
    }
}