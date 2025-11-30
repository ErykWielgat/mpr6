package org.example.service.certification;

import org.example.model.base.Email;
import org.example.model.base.Employee;
import org.example.model.base.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificationServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CommunicationService communicationService;

    @InjectMocks
    private CertificationService service;

    @Captor
    private ArgumentCaptor<Email> emailCaptor;

    // TEST 1: Happy Path - Weryfikacja treści (Spy/Captor)
    @Test
    void shouldSendEmailWithCorrectTrainingNameAndDate() {
        // Arrange
        Employee emp = new Employee("Jan", "Kowalski", "j@k.pl", "Comp", Position.PROGRAMISTA);
        LocalDate expiryDate = LocalDate.now().plusDays(5);

        when(certificateRepository.getExpiringCertificates(30))
                .thenReturn(Map.of(emp, expiryDate));

        // Act
        int sentCount = service.sendRemindersForExpiringCertificates(30);

        // Assert
        verify(communicationService).send(emailCaptor.capture());
        Email capturedEmail = emailCaptor.getValue();

        assertAll("Weryfikacja poprawnej wysyłki",
                () -> assertEquals(1, sentCount, "Powinien zostać wysłany 1 email"),
                () -> assertEquals("j@k.pl", capturedEmail.getRecipient()),
                () -> assertEquals("Przypomnienie o szkoleniu", capturedEmail.getSubject()),
                () -> assertTrue(capturedEmail.getContent().contains("szkolenie BHP"), "Brak nazwy szkolenia"),
                () -> assertTrue(capturedEmail.getContent().contains(expiryDate.toString()), "Brak daty")
        );
    }

    // TEST 2: Przypadek brzegowy - Brak certyfikatów
    @Test
    void shouldNotSendEmailsWhenNoCertificatesExpiring() {
        // Arrange
        when(certificateRepository.getExpiringCertificates(anyInt())).thenReturn(Map.of());

        // Act
        int count = service.sendRemindersForExpiringCertificates(14);

        // Assert
        assertAll("Weryfikacja pustej listy",
                () -> assertEquals(0, count),
                () -> verify(communicationService, never()).send(any())
        );
    }

    // TEST 3: Przypadek brzegowy - Awaria Repozytorium (Exception)
    @Test
    void shouldPropagateExceptionWhenRepositoryFails() {
        // Arrange
        when(certificateRepository.getExpiringCertificates(anyInt()))
                .thenThrow(new RuntimeException("Błąd połączenia z bazą!"));

        // Act & Assert
        assertAll("Weryfikacja błędu repozytorium",
                () -> assertThrows(RuntimeException.class, () -> service.sendRemindersForExpiringCertificates(30)),
                () -> verify(communicationService, never()).send(any()) // Upewniamy się, że nic nie wysłano
        );
    }

    // TEST 4: Przypadek brzegowy - Awaria serwisu wysyłkowego (Exception)
    @Test
    void shouldStopSendingWhenCommunicationServiceFails() {
        // Arrange
        Employee emp1 = new Employee("Jan", "Kowalski", "j@k.pl", "Comp", Position.PROGRAMISTA);
        Employee emp2 = new Employee("Anna", "Nowak", "a@n.pl", "Comp", Position.MANAGER);

        // Mamy 2 osoby do powiadomienia
        when(certificateRepository.getExpiringCertificates(30))
                .thenReturn(Map.of(emp1, LocalDate.now(), emp2, LocalDate.now()));

        // Symulujemy błąd przy KAŻDEJ próbie wysyłki
        doThrow(new RuntimeException("Błąd SMTP"))
                .when(communicationService).send(any(Email.class));

        // Act & Assert
        assertAll("Weryfikacja przerwania procesu po błędzie",
                // Spodziewamy się, że wyjątek poleci dalej
                () -> assertThrows(RuntimeException.class, () -> service.sendRemindersForExpiringCertificates(30)),

                // Proces powinien spróbować wysłać do pierwszej osoby i się wywalić.
                // Nie wiemy, która będzie pierwsza (mapa), ale wiemy, że błąd przerywa pętlę.
                () -> verify(communicationService, atLeast(1)).send(any())
        );
    }

    // TEST 5: Przypadek brzegowy - Repozytorium zwraca null (zamiast pustej mapy)
    @Test
    void shouldThrowNullPointerExceptionWhenRepositoryReturnsNull() {
        // Arrange - błędna implementacja repozytorium zwraca null
        when(certificateRepository.getExpiringCertificates(anyInt())).thenReturn(null);

        // Act & Assert
        assertAll("Weryfikacja null safety",
                () -> assertThrows(NullPointerException.class,
                        () -> service.sendRemindersForExpiringCertificates(30),
                        "Serwis nie jest odporny na null z repozytorium (i to ok, ma rzucić błąd)"),
                () -> verify(communicationService, never()).send(any())
        );
    }
}