import com.promotion.application.DTOs.BenutzerDTO;
import com.promotion.application.backend.Entities.Benutzer;
import com.promotion.application.backend.Repositories.BenutzerRepository;
import com.promotion.application.backend.Services.BenutzerService;
import com.promotion.application.backend.Services.MapperService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BenutzerServiceTest {

    @Mock
    private BenutzerRepository benutzerRepository;

    @Mock
    private MapperService mapperService;

    @InjectMocks
    private BenutzerService benutzerService;

    /**
     * Helper-Methode zum Erstellen eines Dummy-Benutzers.
     */
    private Benutzer createBenutzer(String email) {
        Benutzer b = new Benutzer() {}; 
        b.setId(1L);
        b.setEmail(email);
        b.setBenutzername("testuser");
        b.setPasswort("secret");
        b.setRolle("STUDENT");
        return b;
    }

    @Test
    @DisplayName("Happy Path: getByEmail findet Benutzer und mappt ihn korrekt zu DTO")
    void getByEmail_shouldReturnDto_WhenUserExists() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        String email = "test@user.de";
        Benutzer benutzerEntity = createBenutzer(email);
        
        BenutzerDTO expectedDto = new BenutzerDTO();
        expectedDto.setEmail(email);
        expectedDto.setUsername("testuser");

        when(benutzerRepository.findByEmail(email)).thenReturn(Optional.of(benutzerEntity));
        when(mapperService.convertBenutzerToDTO(benutzerEntity)).thenReturn(expectedDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        BenutzerDTO result = benutzerService.getByEmail(email);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result, "Das Ergebnis sollte nicht null sein");
        assertSame(expectedDto, result, "Der Service sollte exakt das Objekt vom Mapper zurückgeben");
        assertEquals(email, result.getEmail());

        verify(benutzerRepository, times(1)).findByEmail(email);
        verify(mapperService, times(1)).convertBenutzerToDTO(benutzerEntity);
        verifyNoMoreInteractions(benutzerRepository, mapperService);
    }

    @Test
    @DisplayName("Negative Case: getByEmail wirft RuntimeException, wenn Benutzer nicht existiert")
    void getByEmail_shouldThrowException_WhenUserNotFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        String email = "nicht@gefunden.de";
        
        // Das Repository findet nichts
        when(benutzerRepository.findByEmail(email)).thenReturn(Optional.empty());

        // ---------------------------------------------------------
        // ACT & ASSERT
        // ---------------------------------------------------------
        // Wir erwarten, dass der Aufruf eine RuntimeException wirft
        RuntimeException exception = assertThrows(RuntimeException.class, () -> benutzerService.getByEmail(email));

        // Optional: Überprüfen, ob die Fehlermeldung stimmt (basierend auf deinem Stacktrace)
        assertEquals("Benutzer nicht gefunden.", exception.getMessage());

        verify(benutzerRepository).findByEmail(email);
        // Der Mapper darf NICHT aufgerufen werden
        verifyNoInteractions(mapperService);
    }
}