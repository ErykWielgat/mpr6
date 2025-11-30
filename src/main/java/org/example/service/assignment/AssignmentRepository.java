package org.example.service.assignment;

import org.example.model.base.Employee;

public interface AssignmentRepository {
    void saveAssignment(String taskId, Employee employee);
}