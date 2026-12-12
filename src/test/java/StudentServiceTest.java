import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Entities.Student;
import com.promotion.application.backend.Repositories.StudentRepository;
import com.promotion.application.backend.Services.AdressenService;
import com.promotion.application.backend.Services.MapperService;
import com.promotion.application.backend.Services.StudentService;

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
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private MapperService mapperService;

    @Mock
    private AdressenService adressenService;

    @InjectMocks
    private StudentService studentService;

    /* * Szenario: Ein neuer Student wird angelegt.
     * Erwartung: create ruft Mapper auf, integriert die Adresse via AdressenService und speichert via Repository.
     * WICHTIG: Das Ergebnis des Repository-Save wird in ein DTO zurückgemappt.
     */
    @Test
    @DisplayName("Test: Create speichert Student und gibt DTO zurück")
    void create_shouldSaveAndReturnDto() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        StudentDTO inputDto = new StudentDTO();
        inputDto.setMatrikelnummer("123456");

        Student savedEntity = new Student();
        savedEntity.setId(1L);
        savedEntity.setMatrikelnummer("123456");

        StudentDTO outputDto = new StudentDTO();
        outputDto.setId(1L);
        outputDto.setMatrikelnummer("123456");

        when(studentRepository.save(any(Student.class))).thenReturn(savedEntity);
        when(mapperService.convertStudentToDTO(savedEntity)).thenReturn(outputDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        StudentDTO result = studentService.create(inputDto);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals("123456", result.getMatrikelnummer());

        verify(mapperService).updateStudentFromDTO(eq(inputDto), any(Student.class));
        verify(studentRepository).save(any(Student.class));
    }

    /* * Szenario: Alle Studenten werden abgerufen.
     * Erwartung: Das Repository liefert eine Liste von Entities, die jeweils in DTOs gemappt werden.
     * WICHTIG: Die Anzahl der Elemente in der Rückgabeliste muss stimmen.
     */
    @Test
    @DisplayName("Test: FindAll gibt Liste von DTOs zurück")
    void findAll_shouldReturnDtoList() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Student s1 = new Student();
        StudentDTO dto1 = new StudentDTO();

        when(studentRepository.findAll()).thenReturn(List.of(s1));
        when(mapperService.convertStudentToDTO(s1)).thenReturn(dto1);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        List<StudentDTO> result = studentService.findAll();

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(studentRepository).findAll();
        verify(mapperService).convertStudentToDTO(s1);
    }

    /* * Szenario: Ein Student wird anhand der ID gesucht.
     * Erwartung: Wenn gefunden, wird die Entity in ein DTO gemappt und zurückgegeben.
     * WICHTIG: Der Service darf nicht null zurückgeben, wenn die Entity existiert.
     */
    @Test
    @DisplayName("Test: getById gibt DTO zurück, wenn Student existiert")
    void getById_shouldReturnDto_whenStudentExists() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 1L;

        Student student = new Student();
        student.setId(id);
        student.setMatrikelnummer("987654");

        StudentDTO expectedDto = new StudentDTO();
        expectedDto.setId(id);
        expectedDto.setMatrikelnummer("987654");

        when(studentRepository.findById(id)).thenReturn(Optional.of(student));
        when(mapperService.convertStudentToDTO(student)).thenReturn(expectedDto);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        StudentDTO result = studentService.getById(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("987654", result.getMatrikelnummer());

        verify(studentRepository).findById(id);
        verify(mapperService).convertStudentToDTO(student);
    }

    /* * Szenario: Ein nicht existierender Student wird gesucht.
     * Erwartung: Das Repository findet nichts.
     * WICHTIG: Der Service muss null zurückgeben.
     */
    @Test
    @DisplayName("Test: getById gibt null zurück, wenn Student nicht gefunden")
    void getById_shouldReturnNull_whenStudentNotFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 99L;
        when(studentRepository.findById(id)).thenReturn(Optional.empty());

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        StudentDTO result = studentService.getById(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNull(result);

        verify(studentRepository).findById(id);
        verifyNoInteractions(mapperService);
    }

    /* * Szenario: Die Adresse eines Studenten wird abgerufen.
     * Erwartung: Der Student wird geladen und die verknüpfte Adresse zu einem DTO gemappt.
     * WICHTIG: Zugriff erfolgt indirekt über die Student-Entity.
     */
    @Test
    @DisplayName("Test: getAdresseByStudentId navigiert korrekt zu AdresseDTO")
    void getAdresseByStudentId_shouldReturnAdresseDto_whenStudentExists() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long studentId = 5L;

        Adressen adresse = new Adressen();
        adresse.setStadt("Sankt Augustin");

        Student student = new Student();
        student.setId(studentId);
        student.setAdresse(adresse);

        AdresseDTO expectedAdresseDTO = new AdresseDTO();
        expectedAdresseDTO.setStadt("Sankt Augustin");

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(mapperService.convertToAdresseDTO(adresse)).thenReturn(expectedAdresseDTO);

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        AdresseDTO result = studentService.getAdresseByStudentId(studentId);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(result);
        assertEquals("Sankt Augustin", result.getStadt());

        verify(studentRepository).findById(studentId);
        verify(mapperService).convertToAdresseDTO(adresse);
    }

    /* * Szenario: Adresse eines nicht existierenden Studenten abrufen.
     * Erwartung: Repository gibt Empty zurück.
     * WICHTIG: Service gibt null zurück.
     */
    @Test
    @DisplayName("Test: getAdresseByStudentId gibt null zurück bei falscher ID")
    void getAdresseByStudentId_shouldReturnNull_whenStudentNotFound() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long id = 5L;
        when(studentRepository.findById(id)).thenReturn(Optional.empty());

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        AdresseDTO result = studentService.getAdresseByStudentId(id);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNull(result);

        verify(studentRepository).findById(id);
        verifyNoInteractions(mapperService);
    }

    /* * Szenario: Löschen eines Studenten per ID.
     * Erwartung: Der Aufruf wird direkt an das Repository durchgereicht.
     * WICHTIG: Es findet keine komplexe Logik statt.
     */
    @Test
    @DisplayName("Test: deleteById ruft Repository-Löschung auf")
    void deleteById_shouldDelegateToRepository() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        Long idToDelete = 7L;

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        studentService.deleteById(idToDelete);

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        verify(studentRepository).deleteById(idToDelete);
    }
}