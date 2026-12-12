package com.promotion.application.backend.Services;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.AdressenRepository;
import com.promotion.application.backend.Repositories.StelleRepository;
import com.promotion.application.backend.Repositories.UnternehmenRepository;

import lombok.RequiredArgsConstructor;

/** Legt ausschliesslich fiktive Beispieldaten fuer das demo-Profil an. */
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final AdressenRepository adressenRepository;
    private final UnternehmenRepository unternehmenRepository;
    private final StelleRepository stelleRepository;

    @Override
    public void run(String... args) {
        if (stelleRepository.count() > 0) {
            return;
        }

        Unternehmen tech = createCompany(
                "MusterTech GmbH", "Softwareentwicklung", "0261 000000",
                "demo-tech", "tech@example.invalid",
                "Beispielweg", "1", "Koblenz", "56068");
        Unternehmen green = createCompany(
                "Green Future Beispiel AG", "Erneuerbare Energien", "0261 000001",
                "demo-green", "green@example.invalid",
                "Musterallee", "2", "Bonn", "53111");
        Unternehmen digital = createCompany(
                "Digitalwerk Demo GmbH", "IT und Beratung", "0261 000002",
                "demo-digital", "digital@example.invalid",
                "Demostrasse", "3", "Koeln", "50667");

        createJob(tech, "Java Backend Developer",
                "Mitarbeit an einer beispielhaften Spring-Boot-Anwendung und REST-Schnittstellen.",
                "Grundkenntnisse in Java, objektorientierter Programmierung und SQL.",
                "Vollzeit", 52000.0, "Beispielweg", "1", "Koblenz", "56068");
        createJob(tech, "Werkstudent Softwareentwicklung",
                "Unterstuetzung des Entwicklungsteams bei Tests, Fehleranalyse und neuen Funktionen.",
                "Laufendes Informatikstudium und erste Programmiererfahrung.",
                "Teilzeit", 18000.0, "Beispielweg", "1", "Koblenz", "56068");
        createJob(green, "Junior IT-Projektmanager",
                "Unterstuetzung bei der Planung und Koordination digitaler Projekte.",
                "Strukturierte Arbeitsweise und Interesse an digitalen Produkten.",
                "Vollzeit", 45000.0, "Musterallee", "2", "Bonn", "53111");
        createJob(digital, "Frontend Developer",
                "Entwicklung und Pflege moderner Weboberflaechen im Team.",
                "HTML, CSS, JavaScript und Interesse an nutzerfreundlichen Oberflaechen.",
                "Vollzeit", 48000.0, "Demostrasse", "3", "Koeln", "50667");
    }

    private Unternehmen createCompany(String name, String branch, String phone,
            String username, String email, String street, String houseNumber, String city, String postalCode) {
        Adressen address = adressenRepository.save(new Adressen(
                null, street, houseNumber, city, postalCode));

        Unternehmen company = new Unternehmen();
        company.setEmail(email);
        company.setBenutzername(username);
        company.setPasswort("DEMO-LOGIN-DEAKTIVIERT");
        company.setRolle("UNTERNEHMEN");
        company.setFirmenname(name);
        company.setBranche(branch);
        company.setTelefonnummer(phone);
        company.setAdresse(address);
        return unternehmenRepository.save(company);
    }

    private void createJob(Unternehmen company, String title, String description,
            String requirements, String workingTime, Double salary,
            String street, String houseNumber, String city, String postalCode) {
        Adressen address = adressenRepository.save(new Adressen(
                null, street, houseNumber, city, postalCode));

        Stelle job = new Stelle();
        job.setBezeichnung(title);
        job.setBeschreibung(description);
        job.setAnforderungen(requirements);
        job.setArbeitszeit(workingTime);
        job.setGehalt(salary);
        job.setUnternehmen(company);
        job.setAdresse(address);
        stelleRepository.save(job);
    }
}
