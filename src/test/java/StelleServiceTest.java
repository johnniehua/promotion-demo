package com.promotion.application.backend.Services;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.StelleRepository;
import com.promotion.application.backend.Repositories.UnternehmenRepository;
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
class StelleServiceTest {

    @Mock
    private StelleRepository stelleRepository;

    @Mock
    private UnternehmenRepository unternehmenRepository;

    @Mock
    private MapperService mapperService;

    @Mock
    private AdressenService adressenService;

    @InjectMocks
    private StelleService stelleService;

    /* * Szenario: Erfolgreiches Erstellen einer neuen Stelle.
     * Erwartung:
     * 1. Unternehmen wird über Repository gefunden.
     * 2. Mapper überträgt DTO-Daten in Entity.
     * 3. Adresse (falls vorhanden) wird via AdressenService behandelt.
     * 4. Speichern via StelleRepository.
     * 5. Rückgabe als DTO.
     */
    @Test
    @DisplayName("Test: Create lädt Unternehmen, mappt und speichert")
    void create_shouldSaveAndReturnDto() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long unternehmenId = 10L;
        StelleDTO inputDto = new StelleDTO();
        inputDto.setBezeichnung("Junior Java Dev");
        // Optional: Adresse simulieren
        AdresseDTO adresseDTO = new AdresseDTO();
        inputDto.setAdresse(adresseDTO);

        Unternehmen mockUnternehmen = new Unternehmen();
        mockUnternehmen.setId(unternehmenId);

        Stelle savedEntity = new Stelle();
        savedEntity.setId(1L);
        savedEntity.setBezeichnung("Junior Java Dev");

        StelleDTO expectedResultDto = new StelleDTO();
        expectedResultDto.setId(1L);
        expectedResultDto.setBezeichnung("Junior Java Dev");

        // Mocks konfigurieren
        when(unternehmenRepository.findById(unternehmenId)).thenReturn(Optional.of(mockUnternehmen));
        when(adressenService.findOrCreate(adresseDTO)).thenReturn(new Adressen()); // Dummy Adresse zurückgeben
        when(stelleRepository.save(any(Stelle.class))).thenReturn(savedEntity);
        when(mapperService.convertStelleToDTO(savedEntity)).thenReturn(expectedResultDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        StelleDTO result = stelleService.create(inputDto, unternehmenId);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals("Junior Java Dev", result.getBezeichnung());

        // Verifikationen
        verify(unternehmenRepository).findById(unternehmenId);
        verify(mapperService).updateStelleFromDTO(eq(inputDto), any(Stelle.class));
        verify(adressenService).findOrCreate(adresseDTO);
        verify(stelleRepository).save(any(Stelle.class));
        verify(mapperService).convertStelleToDTO(savedEntity);
    }

    /* * Szenario: Abruf einer existierenden Stelle per ID.
     * Erwartung:
     * 1. Repository findet die Entity.
     * 2. Mapper wandelt Entity in DTO um.
     * 3. DTO wird zurückgegeben.
     */
    @Test
    @DisplayName("Test: GetById findet Stelle und mappt zu DTO")
    void getById_shouldReturnDto_whenFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 1L;

        Stelle stelle = new Stelle();
        stelle.setId(id);
        stelle.setBezeichnung("Werkstudent IT");

        StelleDTO expectedDto = new StelleDTO();
        expectedDto.setId(id);
        expectedDto.setBezeichnung("Werkstudent IT");

        when(stelleRepository.findById(id)).thenReturn(Optional.of(stelle));
        when(mapperService.convertStelleToDTO(stelle)).thenReturn(expectedDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        StelleDTO result = stelleService.getById(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Werkstudent IT", result.getBezeichnung());

        verify(stelleRepository).findById(id);
        verify(mapperService).convertStelleToDTO(stelle);
    }

    /* * Szenario: Abruf einer nicht existierenden Stelle per ID.
     * Erwartung:
     * 1. Repository liefert leeres Optional.
     * 2. Service wirft RuntimeException ("Stelle nicht gefunden").
     */
    @Test
    @DisplayName("Test: GetById wirft Exception, wenn ID nicht gefunden")
    void getById_shouldThrowException_whenNotFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 99L;
        when(stelleRepository.findById(id)).thenReturn(Optional.empty());

        // ---------------------------------------------------------
        // ACT & ASSERT
        // ---------------------------------------------------------
        RuntimeException exception = assertThrows(RuntimeException.class, () -> stelleService.getById(id));

        assertEquals("Stelle nicht gefunden", exception.getMessage());

        verify(stelleRepository).findById(id);
        verifyNoInteractions(mapperService);
    }

    /* * Szenario: Abruf aller Stellen (findAll).
     * Erwartung:
     * 1. Repository liefert Liste von Entities.
     * 2. Stream-Mapping nutzt MapperService für jedes Element.
     * 3. Liste von DTOs wird zurückgegeben.
     */
    @Test
    @DisplayName("Test: FindAll mappt alle gefundenen Entities via MapperService")
    void findAll_shouldMapEntitiesToDtos() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Stelle stelle1 = new Stelle();
        stelle1.setId(10L);

        StelleDTO dto1 = new StelleDTO();
        dto1.setId(10L);

        when(stelleRepository.findAll()).thenReturn(List.of(stelle1));
        when(mapperService.convertStelleToDTO(stelle1)).thenReturn(dto1);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        List<StelleDTO> result = stelleService.findAll();

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(10L, result.getFirst().getId());

        verify(stelleRepository).findAll();
        verify(mapperService, times(1)).convertStelleToDTO(stelle1);
    }
}