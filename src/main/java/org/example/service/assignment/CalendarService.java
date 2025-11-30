package org.example.service.assignment;

import org.example.model.base.Employee;
import java.util.List;

public interface CalendarService {
    List<Employee> getAvailableEmployees(int hoursNeeded);
}