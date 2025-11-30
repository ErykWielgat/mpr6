package org.example.service.export;

import org.example.model.base.Employee;
import org.example.model.base.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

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

    @Test
    void shouldRetryExportOnFailure() {
        // Arrange
        // Stubbing: Mamy jakieś dane do eksportu
        when(employeeSource.getAllEmployees()).thenReturn(List.of(new Employee("T", "T", "t@t.pl", "C", Position.STAZYSTA)));
        when(formatter.formatData(anyList())).thenReturn("DANE");

        // Stubbing błędu (Exception Handling):
        // "Za pierwszym razem rzuć błąd, za drugim razem (domyślnie) zrób nic (sukces)"
        doThrow(new RuntimeException("Błąd dysku!"))
                .doNothing()
                .when(fileSystem).write(anyString(), anyString());

        // Act
        service.exportData("plik.csv");

        // Assert
        // Weryfikujemy, czy system próbował zapisać DWA RAZY (raz się nie udało, więc ponowił)
        verify(fileSystem, times(2)).write(anyString(), anyString());
    }
}