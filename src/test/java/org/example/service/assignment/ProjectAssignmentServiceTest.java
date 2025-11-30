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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectAssignmentServiceTest {

    @Mock
    private CalendarService calendarService;
    @Mock
    private CompetenceRepository competenceRepository;
    @Mock
    private AssignmentRepository assignmentRepository;
    @Mock
    private Configuration configuration;

    @InjectMocks
    private ProjectAssignmentService service;

    // TEST 1: Happy Path - Znaleziono pracownika od razu
    @Test
    void shouldAssignTaskSuccessfully() {
        // Arrange
        Employee emp = new Employee("Jan", "Kowalski", "j@k.pl", "Comp", Position.PROGRAMISTA);
        ProjectTask task = new ProjectTask("T1", "Java", 8);

        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of(emp));
        when(competenceRepository.hasSkill(emp, "Java")).thenReturn(true);

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertAll("Weryfikacja sukcesu przydziału",
                () -> assertTrue(result, "Zadanie powinno zostać przypisane"),
                () -> verify(assignmentRepository, times(1)).saveAssignment("T1", emp)
        );
    }

    // TEST 2: Przypadek brzegowy - Brak pracowników w kalendarzu
    @Test
    void shouldNotAssignTaskWhenNoEmployeesAvailable() {
        // Arrange
        ProjectTask task = new ProjectTask("T2", "Java", 8);
        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of());

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertAll("Weryfikacja braku dostępności",
                () -> assertFalse(result, "Nie powinno się udać bez pracowników"),
                () -> verify(assignmentRepository, never()).saveAssignment(any(), any())
        );
    }

    // TEST 3: Przypadek brzegowy - Pracownik dostępny, ale bez umiejętności
    @Test
    void shouldNotAssignTaskWhenEmployeeLacksSkills() {
        // Arrange
        Employee emp = new Employee("Jan", "BezJavy", "j@b.pl", "Comp", Position.PROGRAMISTA);
        ProjectTask task = new ProjectTask("T3", "Java", 8);

        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of(emp));
        when(competenceRepository.hasSkill(emp, "Java")).thenReturn(false);

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertAll("Weryfikacja braku kompetencji",
                () -> assertFalse(result, "Nie powinno się udać bez skilla"),
                () -> verify(assignmentRepository, never()).saveAssignment(any(), any())
        );
    }

    // TEST 4: Logika pętli - Pierwszy nie pasuje, drugi pasuje
    @Test
    void shouldSkipUnskilledAndAssignToNextAvailable() {
        // Arrange
        Employee manager = new Employee("Anna", "Nowak", "a@n.pl", "Comp", Position.MANAGER);
        Employee dev = new Employee("Piotr", "Pro", "p@p.pl", "Comp", Position.PROGRAMISTA);
        ProjectTask task = new ProjectTask("T4", "Python", 5);

        // Kalendarz zwraca 2 osoby
        when(calendarService.getAvailableEmployees(5)).thenReturn(List.of(manager, dev));

        // Manager nie zna Pythona, Dev zna
        when(competenceRepository.hasSkill(manager, "Python")).thenReturn(false);
        when(competenceRepository.hasSkill(dev, "Python")).thenReturn(true);

        // Act
        boolean result = service.assignTask(task);

        // Assert
        assertAll("Weryfikacja wyboru właściwego kandydata",
                () -> assertTrue(result, "Zadanie powinno zostać przypisane"),
                // Upewniamy się, że zapisano Piotra (Dev), a nie Annę
                () -> verify(assignmentRepository).saveAssignment("T4", dev),
                // Upewniamy się, że Anna nie została zapisana
                () -> verify(assignmentRepository, never()).saveAssignment(eq("T4"), eq(manager))
        );
    }

    // TEST 5: Przypadek brzegowy - Błąd bazy danych (wyjątek)
    @Test
    void shouldPropagateExceptionWhenRepositoryFails() {
        // Arrange
        Employee emp = new Employee("Jan", "Kowalski", "j@k.pl", "Comp", Position.PROGRAMISTA);
        ProjectTask task = new ProjectTask("T5", "Java", 8);

        when(calendarService.getAvailableEmployees(8)).thenReturn(List.of(emp));
        when(competenceRepository.hasSkill(emp, "Java")).thenReturn(true);

        // Symulacja awarii zapisu
        doThrow(new RuntimeException("Błąd połączenia z bazą"))
                .when(assignmentRepository).saveAssignment(anyString(), any(Employee.class));

        // Act & Assert
        assertAll("Weryfikacja obsługi błędów",
                () -> assertThrows(RuntimeException.class, () -> service.assignTask(task),
                        "Wyjątek powinien zostać przepuszczony wyżej"),
                // Mimo błędu, próba zapisu powinna była nastąpić
                () -> verify(assignmentRepository).saveAssignment("T5", emp)
        );
    }
}