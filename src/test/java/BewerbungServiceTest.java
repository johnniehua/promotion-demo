import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.backend.Entities.Bewerbung;
import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Repositories.BewerbungRepository;
import com.promotion.application.backend.Services.BewerbungService;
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
class BewerbungServiceTest {

    @Mock
    private BewerbungRepository bewerbungRepository;

    @Mock
    private MapperService mapperService;

    @InjectMocks
    private BewerbungService bewerbungService;

    @Test
    @DisplayName("Happy Path: getStelleByBewerbungId navigiert korrekt von Bewerbung zu Stelle")
    void getStelle_shouldReturnLinkedStelle_WhenBewerbungExists() {
        // ---------------------------------------------------------
        // ARRANGE: Vorbereitung der Testdaten
        // ---------------------------------------------------------
        Long bewerbungId = 1L;
        Long stelleId = 10L;

        // Mock-Entity: Stelle
        Stelle stelle = new Stelle();
        stelle.setId(stelleId);
        stelle.setBezeichnung("Werkstudent IT");

        // Mock-Entity: Bewerbung (verknüpft mit Stelle)
        Bewerbung bewerbung = new Bewerbung();
        bewerbung.setId(bewerbungId);
        bewerbung.setStelle(stelle);

        // Erwartetes DTO vom Mapper
        StelleDTO stelleDTO = new StelleDTO();
        stelleDTO.setId(stelleId);
        stelleDTO.setBezeichnung("Werkstudent IT");

        // Verhalten der Mocks definieren
        when(bewerbungRepository.findById(bewerbungId)).thenReturn(Optional.of(bewerbung));
        when(mapperService.convertStelleToDTO(stelle)).thenReturn(stelleDTO);

        // ---------------------------------------------------------
        // ACT: Ausführung der Service-Methode
        // ---------------------------------------------------------
        StelleDTO result = bewerbungService.getStelleByBewerbungId(bewerbungId);

        // ---------------------------------------------------------
        // ASSERT: Überprüfung der Ergebnisse
        // ---------------------------------------------------------
        assertNotNull(result, "Das Ergebnis sollte nicht null sein, wenn eine Bewerbung existiert");
        assertEquals(stelleId, result.getId());
        assertEquals("Werkstudent IT", result.getBezeichnung());

        // Verifizieren, dass die Mocks korrekt aufgerufen wurden
        verify(bewerbungRepository).findById(bewerbungId);
        verify(mapperService).convertStelleToDTO(stelle);
    }

    @Test
    @DisplayName("Negative Case: getStelleByBewerbungId gibt null zurück, wenn Bewerbung nicht existiert")
    void getStelle_shouldReturnNull_WhenBewerbungNotFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 99L;
        // Repository findet nichts
        when(bewerbungRepository.findById(id)).thenReturn(Optional.empty());

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        StelleDTO result = bewerbungService.getStelleByBewerbungId(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNull(result, "Sollte null zurückgeben, da der Service 'orElse(null)' verwendet");
        
        verify(bewerbungRepository).findById(id);
        // Sicherstellen, dass der Mapper gar nicht erst versucht wurde aufzurufen
        verifyNoInteractions(mapperService);
    }

    @Test
    @DisplayName("Test: DeleteById delegiert korrekt an Repository")
    void deleteById_shouldCallRepoDelete() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long idToDelete = 5L;

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        bewerbungService.deleteById(idToDelete);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        // Prüfen, ob die delete-Methode des Repositories genau 1x mit der ID aufgerufen wurde
        verify(bewerbungRepository, times(1)).deleteById(idToDelete);
        
        // Keine weiteren Interaktionen mit anderen Mocks erwartet
        verifyNoMoreInteractions(bewerbungRepository);
        verifyNoInteractions(mapperService);
    }
}