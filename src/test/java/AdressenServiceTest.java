import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Repositories.AdressenRepository;
import com.promotion.application.backend.Services.AdressenService;
import com.promotion.application.backend.Services.MapperService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdressenServiceTest {

    @Mock
    private AdressenRepository adressenRepository;

    @Mock
    private MapperService mapperService;

    @InjectMocks
    private AdressenService adressenService;

    /* * Szenario: Adresse existiert bereits in der DB.
     * Erwartung: create ruft findOrCreate auf, findet die Entity und mappt sie zurück.
     * WICHTIG: Es darf KEIN save() aufgerufen werden.
     */
    @Test
    @DisplayName("Test: create gibt existierende Adresse zurück (Duplikat-Check)")
    void create_shouldReturnExisting_whenFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        String strasse = "Musterstr.";
        String hausnr = "1";
        String plz = "12345";
        String stadt = "Musterstadt";

        AdresseDTO inputDto = new AdresseDTO();
        inputDto.setStrasse(strasse);
        inputDto.setHausnummer(hausnr);
        inputDto.setPlz(plz);
        inputDto.setStadt(stadt);

        // Vorhandene Entity simulieren
        Adressen existingEntity = new Adressen();
        existingEntity.setId(10L);
        existingEntity.setStrasse(strasse);

        // Mock: Repository findet die Adresse
        when(adressenRepository.findByStrasseAndHausnummerAndPlzAndStadt(strasse, hausnr, plz, stadt))
                .thenReturn(Optional.of(existingEntity));

        // Mock: Mapper wandelt Entity zurück in DTO
        AdresseDTO resultDto = new AdresseDTO();
        resultDto.setId(10L);
        when(mapperService.convertToAdresseDTO(existingEntity)).thenReturn(resultDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        AdresseDTO result = adressenService.create(inputDto);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(10L, result.getId());

        // Verifizieren, dass gesucht wurde
        verify(adressenRepository).findByStrasseAndHausnummerAndPlzAndStadt(strasse, hausnr, plz, stadt);

        // Verifizieren, dass Mapper für Update NICHT gerufen wurde (da Entity existiert)
        verify(mapperService, never()).updateAdresseFromDTO(any(), any());

        // KRITISCH: Save darf NICHT aufgerufen werden
        verify(adressenRepository, never()).save(any());
    }

    /* * Szenario: Adresse ist neu.
     * Erwartung: create findet nichts, mappt DTO auf neue Entity, speichert und gibt DTO zurück.
     */
    @Test
    @DisplayName("Test: create speichert neue Adresse, wenn nicht gefunden")
    void create_shouldSaveNew_whenNotFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        String strasse = "Neuestr.";
        String hausnr = "2";
        String plz = "54321";
        String stadt = "Neustadt";

        AdresseDTO inputDto = new AdresseDTO();
        inputDto.setStrasse(strasse);
        inputDto.setHausnummer(hausnr);
        inputDto.setPlz(plz);
        inputDto.setStadt(stadt);

        // Mock: Repository findet NICHTS
        when(adressenRepository.findByStrasseAndHausnummerAndPlzAndStadt(strasse, hausnr, plz, stadt))
                .thenReturn(Optional.empty());

        // Mock: Save wird aufgerufen und gibt Entity mit neuer ID zurück
        Adressen savedEntity = new Adressen();
        savedEntity.setId(55L);

        when(adressenRepository.save(any(Adressen.class))).thenReturn(savedEntity);

        // Mock: Mapper Result
        AdresseDTO resultDto = new AdresseDTO();
        resultDto.setId(55L);
        when(mapperService.convertToAdresseDTO(savedEntity)).thenReturn(resultDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        AdresseDTO result = adressenService.create(inputDto);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(55L, result.getId());

        // Verify Ablauf
        verify(adressenRepository).findByStrasseAndHausnummerAndPlzAndStadt(strasse, hausnr, plz, stadt);
        // Mapper muss Daten von DTO in die neue Entity schreiben
        verify(mapperService).updateAdresseFromDTO(eq(inputDto), any(Adressen.class));
        // Save muss genau einmal aufgerufen werden
        verify(adressenRepository, times(1)).save(any(Adressen.class));
    }

    @Test
    @DisplayName("Test: getById mapped korrekt zu DTO")
    void getById_shouldReturnDto_whenFound() {
        Long id = 1L;
        Adressen entity = new Adressen();
        entity.setId(id);

        AdresseDTO dto = new AdresseDTO();
        dto.setId(id);

        when(adressenRepository.findById(id)).thenReturn(Optional.of(entity));
        when(mapperService.convertToAdresseDTO(entity)).thenReturn(dto);

        AdresseDTO result = adressenService.getById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(mapperService).convertToAdresseDTO(entity);
    }

    @Test
    @DisplayName("Test: update nutzt Create/Find-Logik und gibt DTO zurück")
    void update_shouldReturnDto() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        AdresseDTO inputDto = new AdresseDTO();
        inputDto.setStadt("Köln");

        // Da update() intern findOrCreate() nutzt, simulieren wir hier den "Found"-Fall
        Adressen foundEntity = new Adressen();
        foundEntity.setId(1L);
        foundEntity.setStadt("Köln");

        when(adressenRepository.findByStrasseAndHausnummerAndPlzAndStadt(any(), any(), any(), any()))
                .thenReturn(Optional.of(foundEntity));

        AdresseDTO expectedDto = new AdresseDTO();
        expectedDto.setStadt("Köln");

        when(mapperService.convertToAdresseDTO(foundEntity)).thenReturn(expectedDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        AdresseDTO result = adressenService.update(inputDto);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals("Köln", result.getStadt());
        verify(mapperService).convertToAdresseDTO(foundEntity);
    }

    @Test
    @DisplayName("Test: findAll gibt Liste von DTOs zurück")
    void findAll_shouldReturnDtoList() {
        Adressen entity = new Adressen();
        entity.setId(1L);

        AdresseDTO dto = new AdresseDTO();
        dto.setId(1L);

        when(adressenRepository.findAll()).thenReturn(List.of(entity));
        when(mapperService.convertToAdresseDTO(entity)).thenReturn(dto);

        List<AdresseDTO> result = adressenService.findAll();

        assertEquals(1, result.size());
        verify(adressenRepository).findAll();
    }

    @Test
    @DisplayName("Test: deleteById delegiert an Repository")
    void deleteById_shouldDelegate() {
        adressenService.deleteById(123L);
        verify(adressenRepository).deleteById(123L);
    }
}