package org.example.service.assignment;

import org.example.model.base.Employee;
import org.example.model.base.Position;
import org.example.model.assignment.ProjectTask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectAssignmentServiceTest {

    // 1. Tworzymy atrapy zależności (zamiast ręcznych klas Stub/Fake/Dummy)
    @Mock
    private CalendarService calendarService;
    @Mock
    private CompetenceRepository competenceRepository;
    @Mock
    private AssignmentRepository assignmentRepository;
    @Mock
    private Configuration configuration;

    //Tworzymy serwis i wstawiamy do niego powyższe mocki
    @InjectMocks
    private ProjectAssignmentService service;

    @Test
    void shouldAssignTaskSuccessfully() {
        // Arrange
        Employee emp = new Employee("Jan", "Kowalski", "j@k.pl", "Comp", Position.PROGRAMISTA);
        ProjectTask task = new ProjectTask("T1", "Java", 8);

        // Stubbing: Uczymy mocki, co mają zwracać (zamiast pisać kod Stuba)
        // "Gdy zapytają o dostępnych pracowników, zwróć listę z Janem"
        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of(emp));

        // "Gdy zapytają, czy Jan ma skill Java, zwróć true"
        when(competenceRepository.hasSkill(emp, "Java")).thenReturn(true);

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertTrue(result, "Zadanie powinno zostać przypisane");

        // Weryfikacja interakcji (zamiast sprawdzania licznika w Spy)
        // "Sprawdź, czy metoda saveAssignment została wywołana dokładnie raz z odpowiednimi argumentami"
        verify(assignmentRepository, times(1)).saveAssignment("T1", emp);
    }

    @Test
    void shouldNotAssignTaskWhenNoEmployeesAvailable() {
        // Arrange
        ProjectTask task = new ProjectTask("T2", "Java", 8);

        // Stubbing: Pusta lista pracowników
        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of());

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertFalse(result, "Nie powinno się udać bez pracowników");

        // Weryfikacja: Upewniamy się, że NIC nie zostało zapisane (bezpieczeństwo)
        verify(assignmentRepository, never()).saveAssignment(any(), any());
    }

    @Test
    void shouldNotAssignTaskWhenEmployeeLacksSkills() {
        // Arrange
        Employee emp = new Employee("Jan", "BezJavy", "j@b.pl", "Comp", Position.PROGRAMISTA);
        ProjectTask task = new ProjectTask("T3", "Java", 8);

        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of(emp));
        // Stubbing: Jan nie ma skilla (zwróć false)
        when(competenceRepository.hasSkill(emp, "Java")).thenReturn(false);

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertFalse(result, "Nie powinno się udać bez kompetencji");
        verify(assignmentRepository, never()).saveAssignment(any(), any());
    }
}