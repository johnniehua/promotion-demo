import com.promotion.application.DTOs.*;
import com.promotion.application.backend.Entities.*;
import com.promotion.application.backend.Services.MapperService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapperServiceTest {

    @InjectMocks
    private MapperService mapperService;

    @Test
    @DisplayName("Test: convertToAdresseDTO mappt einfache Felder 1:1")
    /* Expected Result:
     * 1. Die Felder ID, Strasse, Hausnummer, PLZ, Stadt werden korrekt übertragen.
     */
    void convertToAdresseDTO_shouldMapFields() {
        // arrange
        Adressen entity = new Adressen();
        entity.setId(1L);
        entity.setStrasse("Hauptstr.");
        entity.setHausnummer("10a");
        entity.setPlz("50667");
        entity.setStadt("Köln");

        // act
        AdresseDTO dto = mapperService.convertToAdresseDTO(entity);

        // assert
        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals("Hauptstr.", dto.getStrasse());
        assertEquals("10a", dto.getHausnummer());
        assertEquals("50667", dto.getPlz());
        assertEquals("Köln", dto.getStadt());
    }

    @Test
    @DisplayName("Test: convertStelleToDTO löst Beziehungen auf (Flattening)")
    /* Expected Result:
     * 1. Primitive Felder (Bezeichnung, Gehalt) werden gemappt.
     * 2. Der Firmenname wird aus der Unternehmen-Entity geholt.
     * 3. Die Adressdaten werden direkt in das StelleDTO "geflacht" (StelleDTO hat Stadt, PLZ etc.).
     */
    void convertStelleToDTO_shouldMapDeepFields() {
        // arrange
        // 1. Verknüpftes Unternehmen
        Unternehmen unternehmen = new Unternehmen();
        unternehmen.setFirmenname("Tech Solutions GmbH");

        // 2. Verknüpfte Adresse
        Adressen adresse = new Adressen();
        adresse.setStadt("Berlin");
        adresse.setPlz("10115");
        adresse.setStrasse("Torstr.");
        adresse.setHausnummer("20");

        // 3. Die Stelle selbst
        Stelle stelle = new Stelle();
        stelle.setId(100L);
        stelle.setBezeichnung("Senior Developer");
        stelle.setArbeitszeit("Vollzeit");
        stelle.setGehalt(75000.0);
        stelle.setBeschreibung("Cooler Job");
        stelle.setAnforderungen("Java, Spring");
        stelle.setUnternehmen(unternehmen);
        stelle.setAdresse(adresse);

        // act
        StelleDTO dto = mapperService.convertStelleToDTO(stelle);

        // assert
        assertNotNull(dto);
        assertEquals(100L, dto.getId());
        assertEquals("Senior Developer", dto.getBezeichnung());
        // WICHTIG: Prüfung der aufgelösten Beziehungen
        assertEquals("Tech Solutions GmbH", dto.getUnternehmenName(), "Sollte Firmenname aus dem Unterobjekt holen");
        assertEquals("Berlin", dto.getStadt(), "Sollte Stadt aus dem Adressobjekt holen");
        assertEquals("10115", dto.getPlz());
    }

    @Test
    @DisplayName("Test: convertStelleToDTO behandelt fehlende Adresse (Null-Check)")
    /* Expected Result:
     * 1. Wenn stelle.getAdresse() null ist, stürzt der Mapper nicht ab (NullPointerException).
     * 2. Die Adressfelder im DTO bleiben leer/null.
     */
    void convertStelleToDTO_shouldHandleNullAddress() {
        // arrange
        Stelle stelle = new Stelle();
        stelle.setId(2L);
        stelle.setBezeichnung("Job ohne Ort");
        stelle.setUnternehmen(new Unternehmen()); // Dummy Unternehmen um NPE dort zu vermeiden
        stelle.getUnternehmen().setFirmenname("Remote Corp");
        stelle.setAdresse(null); // KEINE Adresse

        // act
        StelleDTO dto = mapperService.convertStelleToDTO(stelle);

        // assert
        assertNotNull(dto);
        assertEquals("Job ohne Ort", dto.getBezeichnung());
        assertNull(dto.getStadt(), "Stadt sollte null sein, da keine Adresse existiert");
    }

    @Test
    @DisplayName("Test: convertStudentToDTO mappt inkl. Fachbereich-Enum und Adresse")
    /* Expected Result:
     * 1. Basis-User-Daten werden gemappt.
     * 2. Studiengang (String) wird korrekt in Fachbereich (Enum/Objekt) gewandelt.
     * 3. Adresse wird als verschachteltes DTO gemappt.
     */
    void convertStudentToDTO_shouldMapComplexFields() {
        // arrange
        Adressen adresse = new Adressen();
        adresse.setStadt("Bonn");

        Student student = new Student();
        student.setId(5L);
        student.setBenutzername("student1");
        student.setVorname("Max");
        student.setNachname("Muster");
        student.setMatrikelnummer("123456");
        // Hinweis: Hier gehen wir davon aus, dass "Informatik" ein valider String für Fachbereich.fromString() ist
        student.setStudiengang("Informatik"); 
        student.setAdresse(adresse);

        // act
        StudentDTO dto = mapperService.convertStudentToDTO(student);

        // assert
        assertNotNull(dto);
        assertEquals("student1", dto.getBenutzername());
        assertEquals("Max", dto.getVorname());
        assertNotNull(dto.getAdresse(), "Adresse sollte als DTO vorhanden sein");
        assertEquals("Bonn", dto.getAdresse().getStadt());
        // Optional: Fachbereich prüfen, falls möglich
        assertNotNull(dto.getFachbereich()); 
    }

    @Test
    @DisplayName("Test: convertBewerbungToDTO mappt verschachtelte Objekte")
    /* Expected Result:
     * 1. Bewerbung wird gemappt.
     * 2. Das Student-Objekt darin wird komplett zu einem StudentDTO konvertiert.
     * 3. Das Stelle-Objekt darin wird komplett zu einem StelleDTO konvertiert.
     */
    void convertBewerbungToDTO_shouldMapNestedObjects() {
        // arrange
        Student student = new Student();
        student.setBenutzername("stud");
        student.setStudiengang("Informatik"); // Nötig für den internen Aufruf von convertStudentToDTO
        student.setAdresse(new Adressen());

        Unternehmen unternehmen = new Unternehmen(); // Nötig für Stelle-Mapping
        unternehmen.setFirmenname("Firma XY");

        Stelle stelle = new Stelle();
        stelle.setBezeichnung("Praktikum");
        stelle.setUnternehmen(unternehmen);
        stelle.setAdresse(new Adressen());

        Bewerbung bewerbung = new Bewerbung();
        bewerbung.setId(99L);
        bewerbung.setStatus("OFFEN");
        bewerbung.setStudent(student);
        bewerbung.setStelle(stelle);

        // act
        BewerbungDTO dto = mapperService.convertBewerbungToDTO(bewerbung);

        // assert
        assertNotNull(dto);
        assertEquals(99L, dto.getId());
        assertEquals("OFFEN", dto.getStatus());
        
        // Prüfen ob die Unter-DTOs korrekt erstellt wurden
        assertNotNull(dto.getStudent());
        assertEquals("stud", dto.getStudent().getBenutzername());
        
        assertNotNull(dto.getStelle());
        assertEquals("Praktikum", dto.getStelle().getBezeichnung());
    }
}