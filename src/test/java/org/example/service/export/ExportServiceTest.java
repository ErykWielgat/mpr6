package org.example.service.export;

import org.example.model.base.Employee;
import org.example.model.base.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExportServiceTest {

    @Mock
    private FileSystem fileSystem;

    @Mock
    private EmployeeFormatter formatter;

    @Mock
    private EmployeeSource employeeSource;

    @InjectMocks
    private ExportService service;

    // TEST 1: Happy Path - Zapis udany za pierwszym razem
    @Test
    void shouldExportSuccessfullyOnFirstAttempt() {
        // Arrange
        Employee emp = new Employee("T", "T", "t@t.pl", "C", Position.STAZYSTA);
        when(employeeSource.getAllEmployees()).thenReturn(List.of(emp));
        when(formatter.formatData(anyList())).thenReturn("DANE");

        // Act
        service.exportData("plik.csv");

        // Assert
        assertAll("Weryfikacja sukcesu za pierwszym razem",
                // Sprawdzamy, czy zapis wywołano dokładnie raz (bez ponawiania)
                () -> verify(fileSystem, times(1)).write("plik.csv", "DANE")
        );
    }

    // TEST 2: Retry Logic - Pierwszy raz błąd, drugi raz sukces (Twoja logika)
    @Test
    void shouldRetryExportOnFailure() {
        // Arrange
        Employee emp = new Employee("T", "T", "t@t.pl", "C", Position.STAZYSTA);
        when(employeeSource.getAllEmployees()).thenReturn(List.of(emp));
        when(formatter.formatData(anyList())).thenReturn("DANE");

        // Symulacja: Pierwszy zapis rzuca wyjątek, drugi (domyślnie dla void) robi nic (=sukces)
        doThrow(new RuntimeException("Błąd dysku!"))
                .doNothing()
                .when(fileSystem).write(anyString(), anyString());

        // Act
        service.exportData("plik.csv");

        // Assert
        assertAll("Weryfikacja ponowienia próby",
                // Sprawdzamy, czy system próbował zapisać DWA RAZY
                () -> verify(fileSystem, times(2)).write("plik.csv", "DANE")
        );
    }

    // TEST 3: Przypadek brzegowy - Oba zapisy się nie udają (Awaria krytyczna)
    @Test
    void shouldThrowExceptionWhenRetryAlsoFails() {
        // Arrange
        Employee emp = new Employee("T", "T", "t@t.pl", "C", Position.STAZYSTA);
        when(employeeSource.getAllEmployees()).thenReturn(List.of(emp));
        when(formatter.formatData(anyList())).thenReturn("DANE");

        // Symulacja: Błąd przy pierwszym I przy drugim wywołaniu
        doThrow(new RuntimeException("Awaria 1"))
                .doThrow(new RuntimeException("Awaria 2"))
                .when(fileSystem).write(anyString(), anyString());

        // Act & Assert
        assertAll("Weryfikacja błędu krytycznego po ponowieniu",
                // Oczekujemy, że wyjątek z drugiego razu poleci wyżej (nie jest łapany w serwisie)
                () -> assertThrows(RuntimeException.class, () -> service.exportData("plik.csv")),
                // Mimo błędu, system powinien był spróbować dwa razy
                () -> verify(fileSystem, times(2)).write(anyString(), anyString())
        );
    }

    // TEST 4: Przypadek brzegowy - Pusta lista pracowników
    @Test
    void shouldExportEmptyDataCorrectly() {
        // Arrange
        when(employeeSource.getAllEmployees()).thenReturn(Collections.emptyList());
        // Formater powinien dostać pustą listę i zwrócić np. sam nagłówek
        when(formatter.formatData(anyList())).thenReturn("NAGŁÓWEK: BRAK DANYCH");

        // Act
        service.exportData("pusty.txt");

        // Assert
        assertAll("Weryfikacja eksportu pustych danych",
                // Upewniamy się, że formater dostał pustą listę
                () -> verify(formatter).formatData(Collections.emptyList()),
                // Sprawdzamy, czy zapisano wynik formatowania
                () -> verify(fileSystem, times(1)).write("pusty.txt", "NAGŁÓWEK: BRAK DANYCH")
        );
    }
}