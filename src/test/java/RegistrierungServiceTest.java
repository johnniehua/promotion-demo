import com.promotion.application.DTOs.RegisterDTOs.StudentRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.UnternehmenRegistrierungDTO;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Entities.Student;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.BenutzerRepository;
import com.promotion.application.backend.Repositories.StudentRepository;
import com.promotion.application.backend.Repositories.UnternehmenRepository;
import com.promotion.application.backend.Services.AdressenService;
import com.promotion.application.backend.Services.MapperService;
import com.promotion.application.backend.Services.RegistrierungService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrierungServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private UnternehmenRepository unternehmenRepository;
    @Mock
    private BenutzerRepository benutzerRepository;
    @Mock
    private MapperService mapperService;
    @Mock
    private AdressenService adressenService;

    @InjectMocks
    private RegistrierungService registrierungService;

    /* * Szenario: Erfolgreiche Registrierung eines Studenten.
     * Erwartung:
     * 1. Check auf Duplikate -> leer.
     * 2. Mapping DTO -> Entity.
     * 3. Speichern via StudentRepository.
     * WICHTIG: DTO hat KEINE Adresse, daher wird findOrCreate NICHT aufgerufen.
     */
    @Test
    @DisplayName("Test: registerStudent speichert Student (ohne Adresse) erfolgreich")
    void registerStudent_shouldSaveAndReturnDto() {
        // ARRANGE
        StudentRegistrierungDTO inputDto = new StudentRegistrierungDTO();
        inputDto.setEmail("neu@student.de");
        inputDto.setBenutzername("neuerStudent");
        inputDto.setAdresse(null); // WICHTIG: Keine Adresse

        Student mappedEntity = new Student();
        Student savedEntity = new Student();
        StudentDTO outputDto = new StudentDTO();

        // 1. Keine Duplikate
        when(benutzerRepository.existsByEmail("neu@student.de")).thenReturn(false);
        when(benutzerRepository.findByBenutzername("neuerStudent")).thenReturn(Optional.empty());

        // 2. Mapping
        when(mapperService.createStudentEntityFromRegistration(inputDto)).thenReturn(mappedEntity);

        // 3. Save
        when(studentRepository.save(mappedEntity)).thenReturn(savedEntity);

        // 4. Return Mapping
        when(mapperService.convertStudentToDTO(savedEntity)).thenReturn(outputDto);

        // ACT
        StudentDTO result = registrierungService.registerStudent(inputDto);

        // ASSERT
        assertNotNull(result);
        verify(benutzerRepository).existsByEmail("neu@student.de");
        verify(mapperService).createStudentEntityFromRegistration(inputDto);
        verify(studentRepository).save(mappedEntity);
    }

    /* * Szenario: Registrierung scheitert, weil E-Mail bereits existiert.
     * Erwartung: Exception wird geworfen, Speichern wird verhindert.
     */
    @Test
    @DisplayName("Test: registerStudent wirft Exception bei existierender E-Mail")
    void registerStudent_shouldThrow_whenEmailExists() {
        // ARRANGE
        StudentRegistrierungDTO inputDto = new StudentRegistrierungDTO();
        inputDto.setEmail("alt@student.de");
        inputDto.setBenutzername("neu");

        when(benutzerRepository.existsByEmail("alt@student.de")).thenReturn(true);

        // ACT & ASSERT
        RegistrierungService.RegistrationException ex = assertThrows(
                RegistrierungService.RegistrationException.class,
                () -> registrierungService.registerStudent(inputDto)
        );

        assertEquals("EMAIL_ALREADY_EXISTS", ex.getMessage());
        verify(studentRepository, never()).save(any());
    }

    /* * Szenario: Registrierung scheitert, weil Benutzername bereits existiert.
     * Erwartung: Exception wird geworfen.
     */
    @Test
    @DisplayName("Test: registerStudent wirft Exception bei existierendem Benutzername")
    void registerStudent_shouldThrow_whenUsernameExists() {
        // ARRANGE
        StudentRegistrierungDTO inputDto = new StudentRegistrierungDTO();
        inputDto.setEmail("neu@student.de");
        inputDto.setBenutzername("belegt");

        when(benutzerRepository.existsByEmail("neu@student.de")).thenReturn(false);
        when(benutzerRepository.findByBenutzername("belegt")).thenReturn(Optional.of(new Student()));

        // ACT & ASSERT
        RegistrierungService.RegistrationException ex = assertThrows(
                RegistrierungService.RegistrationException.class,
                () -> registrierungService.registerStudent(inputDto)
        );

        assertEquals("USERNAME_ALREADY_EXISTS", ex.getMessage());
        verify(studentRepository, never()).save(any());
    }

    /* * Szenario: Erfolgreiche Registrierung eines Unternehmens.
     * WICHTIG: Auch hier ohne Adresse, um findOrCreate zu vermeiden.
     */
    @Test
    @DisplayName("Test: registerUnternehmen speichert Unternehmen (ohne Adresse) erfolgreich")
    void registerUnternehmen_shouldSaveAndReturnDto() {
        // ARRANGE
        UnternehmenRegistrierungDTO inputDto = new UnternehmenRegistrierungDTO();
        inputDto.setEmail("firma@test.de");
        inputDto.setBenutzername("firma");
        inputDto.setAdresse(null); // WICHTIG: Keine Adresse

        Unternehmen mappedEntity = new Unternehmen();
        Unternehmen savedEntity = new Unternehmen();
        UnternehmenDTO outputDto = new UnternehmenDTO();

        when(benutzerRepository.existsByEmail("firma@test.de")).thenReturn(false);
        when(benutzerRepository.findByBenutzername("firma")).thenReturn(Optional.empty());
        when(mapperService.createUnternehmenEntityFromRegistration(inputDto)).thenReturn(mappedEntity);
        when(unternehmenRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(mapperService.convertToUnternehmenDTO(savedEntity)).thenReturn(outputDto);

        // ACT
        UnternehmenDTO result = registrierungService.registerUnternehmen(inputDto);

        // ASSERT
        assertNotNull(result);
        verify(unternehmenRepository).save(mappedEntity);
    }

    /* * Szenario: Simple Prüfung auf E-Mail Verfügbarkeit.
     */
    @Test
    @DisplayName("Test: isEmailTaken delegiert an Repository")
    void isEmailTaken_shouldDelegate() {
        // ARRANGE
        String mail = "test@mail.de";
        when(benutzerRepository.existsByEmail(mail)).thenReturn(true);

        // ACT
        boolean result = registrierungService.isEmailTaken(mail);

        // ASSERT
        assertTrue(result);
        verify(benutzerRepository).existsByEmail(mail);
    }
}