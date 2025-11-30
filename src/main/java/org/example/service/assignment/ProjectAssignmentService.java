package org.example.service.assignment;

import org.example.model.base.Employee;
import org.example.model.assignment.ProjectTask;

import java.util.List;

public class ProjectAssignmentService {
    private final CalendarService calendar;
    private final CompetenceRepository competences;
    private final AssignmentRepository assignments;
    private final Configuration config;

    public ProjectAssignmentService(CalendarService calendar, CompetenceRepository competences,
                                    AssignmentRepository assignments, Configuration config) {
        this.calendar = calendar;
        this.competences = competences;
        this.assignments = assignments;
        this.config = config;
    }

    public boolean assignTask(ProjectTask task) {
        List<Employee> candidates = calendar.getAvailableEmployees(task.getEstimatedHours());

        for (Employee emp : candidates) {
            if (competences.hasSkill(emp, task.getRequiredSkill())) {
                assignments.saveAssignment(task.getTaskId(), emp);
                return true;
            }
        }

        return false;
    }
}