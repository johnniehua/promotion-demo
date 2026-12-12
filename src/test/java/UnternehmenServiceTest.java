import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.UnternehmenRepository;
import com.promotion.application.backend.Services.AdressenService;
import com.promotion.application.backend.Services.MapperService;
import com.promotion.application.backend.Services.UnternehmenService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnternehmenServiceTest {

    @Mock
    private UnternehmenRepository unternehmenRepository;

    @Mock
    private MapperService mapperService;

    @Mock
    private AdressenService adressenService;

    @InjectMocks
    private UnternehmenService unternehmenService;

    /* * Szenario: Ein neues Unternehmen wird angelegt.
     * Erwartung: create ruft Mapper auf, integriert die Adresse via AdressenService und speichert via Repository.
     * WICHTIG: Das Ergebnis des Repository-Save wird in ein DTO zurückgemappt.
     */
    @Test
    @DisplayName("Test: Create speichert Unternehmen und gibt DTO zurück")
    void create_shouldSaveAndReturnDto() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        UnternehmenDTO inputDto = new UnternehmenDTO();
        inputDto.setFirmenname("Test GmbH");

        Unternehmen savedEntity = new Unternehmen();
        savedEntity.setId(1L);
        savedEntity.setFirmenname("Test GmbH");

        UnternehmenDTO outputDto = new UnternehmenDTO();
        outputDto.setId(1L);
        outputDto.setFirmenname("Test GmbH");

        when(unternehmenRepository.save(any(Unternehmen.class))).thenReturn(savedEntity);
        when(mapperService.convertToUnternehmenDTO(savedEntity)).thenReturn(outputDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        UnternehmenDTO result = unternehmenService.create(inputDto);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals("Test GmbH", result.getFirmenname());

        verify(mapperService).updateUnternehmenFromDTO(eq(inputDto), any(Unternehmen.class));
        verify(unternehmenRepository).save(any(Unternehmen.class));
    }

    /* * Szenario: Alle Unternehmen werden abgerufen.
     * Erwartung: Das Repository liefert eine Liste von Entities, die jeweils in DTOs gemappt werden.
     * WICHTIG: Die Anzahl der Elemente in der Rückgabeliste muss stimmen.
     */
    @Test
    @DisplayName("Test: FindAll gibt Liste von DTOs zurück")
    void findAll_shouldReturnDtoList() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Unternehmen u1 = new Unternehmen();
        UnternehmenDTO dto1 = new UnternehmenDTO();

        when(unternehmenRepository.findAll()).thenReturn(List.of(u1));
        when(mapperService.convertToUnternehmenDTO(u1)).thenReturn(dto1);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        List<UnternehmenDTO> result = unternehmenService.findAll();

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(unternehmenRepository).findAll();
        verify(mapperService).convertToUnternehmenDTO(u1);
    }

    /* * Szenario: Ein Unternehmen wird anhand der ID gesucht.
     * Erwartung: Wenn gefunden, wird die Entity in ein DTO gemappt und zurückgegeben.
     * WICHTIG: Der Service darf nicht null zurückgeben, wenn die Entity existiert.
     */
    @Test
    @DisplayName("Test: getById gibt DTO zurück, wenn Unternehmen existiert")
    void getById_shouldReturnDto_WhenFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 1L;
        Unternehmen u = new Unternehmen();
        u.setId(id);

        UnternehmenDTO dto = new UnternehmenDTO();
        dto.setId(id);

        when(unternehmenRepository.findById(id)).thenReturn(Optional.of(u));
        when(mapperService.convertToUnternehmenDTO(u)).thenReturn(dto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        UnternehmenDTO result = unternehmenService.getById(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(unternehmenRepository).findById(id);
        verify(mapperService).convertToUnternehmenDTO(u);
    }

    /* * Szenario: Stellenangebote eines existierenden Unternehmens werden abgefragt.
     * Erwartung: Das Unternehmen wird gefunden, die Stellenliste extrahiert und gemappt.
     * WICHTIG: Es wird eine Liste von StelleDTOs zurückgegeben.
     */
    @Test
    @DisplayName("Test: getStellenByUnternehmensId gibt Liste von DTOs zurück")
    void getStellen_shouldReturnList_whenCompanyExists() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 42L;

        Stelle stelle = new Stelle();
        stelle.setId(100L);
        stelle.setBezeichnung("Java Dev");

        Set<Stelle> stellenSet = new HashSet<>();
        stellenSet.add(stelle);

        Unternehmen unternehmen = new Unternehmen();
        unternehmen.setId(id);
        unternehmen.setStellen(stellenSet);

        StelleDTO stelleDTO = new StelleDTO();
        stelleDTO.setId(100L);
        stelleDTO.setBezeichnung("Java Dev");

        when(unternehmenRepository.findById(id)).thenReturn(Optional.of(unternehmen));
        when(mapperService.convertStelleToDTO(stelle)).thenReturn(stelleDTO);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        List<StelleDTO> result = unternehmenService.getStellenByUnternehmensId(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Java Dev", result.getFirst().getBezeichnung());

        verify(unternehmenRepository).findById(id);
        verify(mapperService).convertStelleToDTO(stelle);
    }

    /* * Szenario: Stellenangebote eines nicht existierenden Unternehmens werden abgefragt.
     * Erwartung: Das Repository findet kein Unternehmen.
     * WICHTIG: Der Service muss null zurückgeben und darf keinen Mapper aufrufen.
     */
    @Test
    @DisplayName("Test: getStellenByUnternehmensId gibt null zurück, wenn Firma nicht existiert")
    void getStellen_shouldReturnNull_whenCompanyMissing() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 99L;
        when(unternehmenRepository.findById(id)).thenReturn(Optional.empty());

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        List<StelleDTO> result = unternehmenService.getStellenByUnternehmensId(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNull(result);
        verify(unternehmenRepository).findById(id);
        verifyNoInteractions(mapperService);
    }

    /* * Szenario: Die Adresse eines Unternehmens wird abgerufen.
     * Erwartung: Das Unternehmen wird geladen und die verknüpfte Adresse zu einem DTO gemappt.
     * WICHTIG: Zugriff erfolgt indirekt über die Unternehmens-Entity.
     */
    @Test
    @DisplayName("Test: getAdresseByUnternehmensId navigiert zu AdresseDTO")
    void getAdresse_shouldReturnDto_whenCompanyExists() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 5L;

        Adressen adresse = new Adressen();
        adresse.setStadt("Köln");

        Unternehmen unternehmen = new Unternehmen();
        unternehmen.setId(id);
        unternehmen.setAdresse(adresse);

        AdresseDTO adresseDTO = new AdresseDTO();
        adresseDTO.setStadt("Köln");

        when(unternehmenRepository.findById(id)).thenReturn(Optional.of(unternehmen));
        when(mapperService.convertToAdresseDTO(adresse)).thenReturn(adresseDTO);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        AdresseDTO result = unternehmenService.getAdresseByUnternehmensId(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals("Köln", result.getStadt());
        verify(mapperService).convertToAdresseDTO(adresse);
    }

    /* * Szenario: Löschen eines Unternehmens per ID.
     * Erwartung: Der Aufruf wird direkt an das Repository durchgereicht.
     * WICHTIG: Es findet keine komplexe Logik statt.
     */
    @Test
    @DisplayName("Test: DeleteById delegiert an Repository")
    void deleteById_shouldDelegate() {
        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        unternehmenService.deleteById(123L);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        verify(unternehmenRepository).deleteById(123L);
    }
}