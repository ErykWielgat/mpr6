package org.example.service.certification;
import org.example.model.base.Email;
import org.example.model.base.Employee;
import java.time.LocalDate;
import java.util.Map;

public class CertificationService {
    private final CertificateRepository repository;
    private final CommunicationService communicationService;

    public CertificationService(CertificateRepository repository,
                                CommunicationService communicationService) {
        this.repository = repository;
        this.communicationService = communicationService;
    }

    public int sendRemindersForExpiringCertificates(int daysThreshold) {
        Map<Employee, LocalDate> expiring = repository.getExpiringCertificates(daysThreshold);
        int count = 0;

        for (Map.Entry<Employee, LocalDate> entry : expiring.entrySet()) {
            Employee emp = entry.getKey();
            LocalDate expiryDate = entry.getValue();

            // Logika biznesowa: Tworzenie maila z nazwą szkolenia
            String subject = "Przypomnienie o szkoleniu";
            String content = "Witaj " + emp.getFirstName() +
                    ", Twoje szkolenie BHP wygasa dnia: " + expiryDate;

            // Tworzymy obiekt DTO
            Email email = new Email(emp.getEmail(), subject, content);

            // Wysyłamy
            communicationService.send(email);
            count++;
        }
        return count;
    }
}