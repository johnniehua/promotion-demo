//package legacy;
//
//import com.promotion.application.DTOs.BenutzerDTO;
//import com.promotion.application.registration.*;
//import com.promotion.application.registration.RegistrationResult.*;
//import com.promotion.application.legacy.user.*;
//import com.promotion.application.Application;
//import org.junit.jupiter.api.Disabled;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@Disabled("Legacy-Test, wird nicht mehr verwendet")
//
//@SpringBootTest(classes = Application.class)
//public class RegistrationControlTest {
//    @Autowired
//    private RegistrationControl control;
//
//    @Test
//    @DisplayName("Test User with Valid Data")
//    /* Expected Result
//     * 1. Registrationresult is Succesfull
//     * 2. Registrationresult does not Fail with valid data
//     * 3. Errorlist is empty
//    */
//    void registerUser_with_validdata(){
//        //arrange
//        UserDTO userDTO = UserDTOFactory.createValidUser();
//
//        //act
//        RegistrationResult result = control.registerUser(userDTO);
//
//        //assert
//        assertTrue(result instanceof RegistrationSuccess);
//        assertFalse(result instanceof RegistrationFailure);
//    }
//
//    @Test
//    @DisplayName("Test User with invalid Mail address")
//    /* Expected Result
//     * 1. Registrationresult fails
//     * 2. Registrationresult does not success with invalid data
//     * 3. Errorlist contains the correct error ("Fehler: Email nicht valide (kein @ Symbol)")
//     */
//    void registerUser_with_invaliddata(){
//        //arrange
//        UserDTO userDTO = UserDTOFactory.createInvalidUser_InvalidEmail();
//
//        //act
//        RegistrationResult result = control.registerUser(userDTO);
//
//        //assert
//        assertTrue(result instanceof RegistrationFailure);
//        assertFalse(result instanceof RegistrationSuccess);
//
//        RegistrationFailure failure = (RegistrationFailure) result;
//        List<String> errors = failure.getErrors();
//        assertFalse(errors.isEmpty());
//        assertTrue(errors.contains("Fehler: Email nicht valide (kein @ Symbol)"));
//    }
//
//
//
//    @Test
//    @DisplayName("Test User with invalid password length")
//    /* Expected Result
//     * 1. RegistrationFailure is in result
//     * 2. RegistrationSuccess is not in result
//     * 3. Errorlist contains the correct error ("Fehler: Password nicht vorhanden")
//     */
//    void registerUser_with_invalidpasswordlength(){
//        //arrange
//        UserDTO userDTO = UserDTOFactory.createInvalidUser_ShortPassword();
//
//        //act
//        RegistrationResult result = control.registerUser(userDTO);
//
//        //assert
//        assertTrue(result instanceof RegistrationFailure);
//        assertFalse(result instanceof RegistrationSuccess);
//
//        RegistrationFailure failure = (RegistrationFailure) result;
//        List<String> errors = failure.getErrors();
//        assertFalse(errors.isEmpty());
//        assertTrue(errors.contains("Fehler: Password nicht vorhanden"));
//    }
//
//    @Test
//    @DisplayName("Test User with multiple errors")
//    /* Expected Result
//     * 1. Registrationresult fails
//     * 2. Registrationresult does not success with invalid data
//     * 3. Errors contains the correct errors
//     *    3.1  ("Fehler: Username ist nicht vorhanden.")
//     *    3.2  ("Fehler: Password nicht vorhanden")
//     *    3.3  ("Fehler: Email nicht valide (kein @ Symbol)")
//     */
//
//    void registerUser_with_multipleerrors(){
//        UserDTO userDTO = UserDTOFactory.createInvalidUser_MultipleErrors();
//
//        BenutzerDTO result = control.registerStudent(userDTO);
//        assertTrue(result instanceof RegistrationFailure);
//        assertFalse(result instanceof RegistrationSuccess);
//
//        RegistrationFailure failure = (RegistrationFailure) result;
//        List<String> errors = failure.getErrors();
//        assertFalse(errors.isEmpty());
//        assertTrue(errors.contains("Fehler: Username ist nicht vorhanden."));
//        assertTrue(errors.contains("Fehler: Password nicht vorhanden"));
//        assertTrue(errors.contains("Fehler: Email nicht valide (kein @ Symbol)"));
//    }
//
//
//    @Test
//    @DisplayName("RegistrationFailure can not be created with empty error list")
//    /* Expected Result
//     * 1. Excepetion is thrown if error list is empty
//    */
//    void registrationFailure_empty_list_exception(){
//        //arrange
//        List<String> emptyList = List.of();
//
//        //act & assert
//        assertThrows(IllegalArgumentException.class, () -> new RegistrationFailure(emptyList));
//    }
//
//    @Test
//    @DisplayName("RegistrationFailure can not be created with error list is null")
//        /* Expected Result
//         * 1. Excepetion is thrown if error list is null
//         */
//    void registrationFailure_null_list_exception(){
//        //act & assert
//        assertThrows(IllegalArgumentException.class, () -> new RegistrationFailure(null));
//    }
//
//
//
//
//}
