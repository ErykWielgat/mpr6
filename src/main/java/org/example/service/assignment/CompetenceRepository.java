package org.example.service.assignment;
import org.example.model.base.Employee;

public interface CompetenceRepository {
    boolean hasSkill(Employee employee, String skill);
    void addSkill(Employee employee, String skill);
}