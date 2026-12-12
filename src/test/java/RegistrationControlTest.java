import com.promotion.application.DTOs.RegisterDTOs.StudentRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.UnternehmenRegistrierungDTO;
import com.promotion.application.backend.Services.RegistrierungService;
import com.promotion.application.registration.RegistrationControl;
import com.promotion.application.registration.RegistrationResult.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationControlTest {

    @Mock
    private RegistrierungService registrierungService;

    @InjectMocks
    private RegistrationControl registrationControl;

    /* * Szenario: Überprüfung einer bereits registrierten E-Mail.
     * Erwartung: Service meldet "true", Control gibt RegistrationEmailAlreadyRegistered zurück.
     * WICHTIG: Es darf kein Success-Objekt zurückkommen.
     */
    @Test
    @DisplayName("Test: checkUserValidity liefert EmailError wenn Email vergeben")
    void checkUserValidity_shouldReturnEmailError_whenTaken() {
        // ARRANGE
        String email = "taken@test.de";
        when(registrierungService.isEmailTaken(email)).thenReturn(true);

        // ACT
        RegistrationResult result = registrationControl.checkUserValidity(email);

        // ASSERT
        assertInstanceOf(RegistrationEmailAlreadyRegistered.class, result);
        verify(registrierungService).isEmailTaken(email);
    }

    /* * Szenario: Überprüfung einer freien E-Mail.
     * Erwartung: Service meldet "false", Control gibt RegistrationSuccess zurück.
     */
    @Test
    @DisplayName("Test: checkUserValidity liefert Success wenn Email frei")
    void checkUserValidity_shouldReturnSuccess_whenFree() {
        // ARRANGE
        String email = "free@test.de";
        when(registrierungService.isEmailTaken(email)).thenReturn(false);

        // ACT
        RegistrationResult result = registrationControl.checkUserValidity(email);

        // ASSERT
        assertInstanceOf(RegistrationSuccess.class, result);
    }

    /* * Szenario: Studenten-Registrierung läuft erfolgreich durch.
     * Erwartung: Service wirft keine Exception, Control gibt Success zurück.
     * WICHTIG: Rückgabewert des Services wird ignoriert, nur Exception-Flow ist relevant.
     */
    @Test
    @DisplayName("Test: registerStudent liefert Success bei erfolgreicher Registrierung")
    void registerStudent_shouldReturnSuccess_whenServiceSucceeds() {
        // ARRANGE
        StudentRegistrierungDTO dto = new StudentRegistrierungDTO();

        // ACT
        RegistrationResult result = registrationControl.registerStudent(dto);

        // ASSERT
        assertInstanceOf(RegistrationSuccess.class, result);
        verify(registrierungService).registerStudent(dto);
    }

    /* * Szenario: Studenten-Registrierung scheitert wegen existierender E-Mail.
     * Erwartung: Service wirft RegistrationException("EMAIL_ALREADY_EXISTS"), Control mappt auf EmailAlreadyRegistered.
     */
    @Test
    @DisplayName("Test: registerStudent fängt Email-Exception korrekt ab")
    void registerStudent_shouldMapEmailException() {
        // ARRANGE
        StudentRegistrierungDTO dto = new StudentRegistrierungDTO();
        doThrow(new RegistrierungService.RegistrationException("EMAIL_ALREADY_EXISTS"))
                .when(registrierungService).registerStudent(dto);

        // ACT
        RegistrationResult result = registrationControl.registerStudent(dto);

        // ASSERT
        assertInstanceOf(RegistrationEmailAlreadyRegistered.class, result);
    }

    /* * Szenario: Studenten-Registrierung scheitert wegen existierendem Benutzername.
     * Erwartung: Service wirft RegistrationException("USERNAME_ALREADY_EXISTS"), Control mappt auf UsernameAlreadyRegistered.
     */
    @Test
    @DisplayName("Test: registerStudent fängt Username-Exception korrekt ab")
    void registerStudent_shouldMapUsernameException() {
        // ARRANGE
        StudentRegistrierungDTO dto = new StudentRegistrierungDTO();
        doThrow(new RegistrierungService.RegistrationException("USERNAME_ALREADY_EXISTS"))
                .when(registrierungService).registerStudent(dto);

        // ACT
        RegistrationResult result = registrationControl.registerStudent(dto);

        // ASSERT
        assertInstanceOf(RegistrationUsernameAlreadyRegistered.class, result);
    }

    /* * Szenario: Unbekannter Systemfehler bei Registrierung.
     * Erwartung: Generische Exception wird gefangen und in RegistrationFailure verpackt.
     */
    @Test
    @DisplayName("Test: registerStudent fängt generische Exception als Failure")
    void registerStudent_shouldReturnFailure_onGenericError() {
        // ARRANGE
        StudentRegistrierungDTO dto = new StudentRegistrierungDTO();
        doThrow(new RuntimeException("Datenbank down"))
                .when(registrierungService).registerStudent(dto);

        // ACT
        RegistrationResult result = registrationControl.registerStudent(dto);

        // ASSERT
        assertInstanceOf(RegistrationFailure.class, result);
        RegistrationFailure failure = (RegistrationFailure) result;
        assertTrue(failure.getErrors().getFirst().contains("Datenbank down"));
    }

    /* * Szenario: Unternehmens-Registrierung (Stellvertretend für identische Logik wie Student).
     * Erwartung: Success bei fehlerfreiem Durchlauf.
     */
    @Test
    @DisplayName("Test: registerUnternehmen liefert Success")
    void registerUnternehmen_shouldReturnSuccess() {
        // ARRANGE
        UnternehmenRegistrierungDTO dto = new UnternehmenRegistrierungDTO();

        // ACT
        RegistrationResult result = registrationControl.registerUnternehmen(dto);

        // ASSERT
        assertInstanceOf(RegistrationSuccess.class, result);
        verify(registrierungService).registerUnternehmen(dto);
    }
}