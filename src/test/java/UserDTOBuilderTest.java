import com.promotion.application.legacy.user.Occupation;
import com.promotion.application.legacy.user.UserDTO;
import com.promotion.application.legacy.user.UserDTOBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserDTOBuilderTest {

    @Test
    @DisplayName("Test: Builder initialisiert mit Standardwerten")
    /* Expected Result:
     * 1. Ein UserDTO Objekt wird erfolgreich erstellt.
     * 2. Die Felder (Username, Email, Passwort) enthalten die im Konstruktor
     * des Builders definierten Hardcoded-Defaults.
     * 3. Felder, die im Builder-Konstruktor nicht gesetzt werden (Zugehoerigkeit), sind null.
     */
    void buildUser_with_defaults() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        UserDTOBuilder builder = new UserDTOBuilder();

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        UserDTO user = builder.build();

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertNotNull(user, "UserDTO Instanz sollte erstellt worden sein");
        
        // Prüfung der Defaults aus dem Builder-Konstruktor
        assertEquals("defaultUser", user.getUsername(), "Standard-Benutzername stimmt nicht");
        assertEquals("default@example.com", user.getEmail(), "Standard-Email stimmt nicht");
        assertEquals("defaultPassword123", user.getPassword(), "Standard-Passwort stimmt nicht");
        
        // Prüfung auf null für nicht initialisierte Felder
        assertNull(user.getZugehoerigkeit(), "Zugehörigkeit sollte standardmäßig null sein, da nicht im Konstruktor gesetzt");
    }

    @Test
    @DisplayName("Test: Builder akzeptiert Custom Values via Daisy Chaining")
    /* Expected Result:
     * 1. Alle Felder des resultierenden UserDTOs entsprechen exakt den übergebenen Werten.
     * 2. Das Daisy-Chaining (Rückgabe von 'this') funktioniert korrekt.
     * 3. Standardwerte werden überschrieben.
     */
    void buildUser_with_custom_values() {
        // ---------------------------------------------------------
        // ARRANGE
        // ---------------------------------------------------------
        String expectedUsername = "BuilderBob";
        String expectedEmail = "bob@builder.com";
        String expectedPassword = "SecurePassword123";
        Occupation expectedZugehoerigkeit = Occupation.STUDENT;

        // ---------------------------------------------------------
        // ACT
        // ---------------------------------------------------------
        // Nutzung der Fluent API (Method Chaining)
        UserDTO user = new UserDTOBuilder()
                .withUsername(expectedUsername)
                .withEmail(expectedEmail)
                .withPassword(expectedPassword)
                .withZugehoerigkeit(expectedZugehoerigkeit)
                .build();

        // ---------------------------------------------------------
        // ASSERT
        // ---------------------------------------------------------
        assertEquals(expectedUsername, user.getUsername());
        assertEquals(expectedEmail, user.getEmail());
        assertEquals(expectedPassword, user.getPassword());
        assertEquals(expectedZugehoerigkeit, user.getZugehoerigkeit());

        // Explizite Prüfung, dass Defaults überschrieben wurden (Safety Check)
        assertNotEquals("defaultUser", user.getUsername());
        assertNotEquals("defaultPassword123", user.getPassword());
    }
}