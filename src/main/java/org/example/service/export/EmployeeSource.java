package org.example.service.export;

import org.example.model.base.Employee;
import java.util.List;

public interface EmployeeSource {
    List<Employee> getAllEmployees();
}