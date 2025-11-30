package org.example.service.certification;

import org.example.model.base.Employee;
import java.time.LocalDate;
import java.util.Map;

public interface CertificateRepository {
    // Zwraca mapę: Pracownik -> Data wygaśnięcia
    Map<Employee, LocalDate> getExpiringCertificates(int daysThreshold);
}