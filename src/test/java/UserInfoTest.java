package test;

import DigitalScroll.UserInfo;
import DigitalScroll.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserInfoTest {
    UserInfo user;

    @BeforeEach
    public void setUp() {
        String fullName = "Test User";
        int userID = 101;
        String password = "TestPassword123";
        String emailAddress = "test@email.com";
        String phoneNumber = "1234567890";
        String username = "TestUser";
        user = new UserInfo(fullName, userID, password, emailAddress, phoneNumber, username);
        user.setUserType("normal");
    }

    @Test
    public void testGetters() {
        assertEquals("Test User", user.getFullName());
        assertEquals(101, user.getUserID());
        assertEquals("TestPassword123", user.getPassword());
        assertEquals("test@email.com", user.getEmailAddress());
        assertEquals("1234567890", user.getPhoneNumber());
        assertEquals("TestUser", user.getUsername());
        assertEquals(UserType.NORMAL, user.getUserType());
    }

    @Test
    public void testSetters() {
        assertTrue(user.setFullName("Test Set"));
        assertEquals("Test Set", user.getFullName());

        assertTrue(user.setUserID(21));
        assertEquals(21, user.getUserID());

        assertTrue(user.setPassword("NewPass123"));
        assertEquals("NewPass123", user.getPassword());

        assertTrue(user.setEmailAddress("newtest@email.com"));
        assertEquals("newtest@email.com", user.getEmailAddress());

        assertTrue(user.setPhoneNumber("0987654321"));
        assertEquals("0987654321", user.getPhoneNumber());

        assertTrue(user.setUsername("NewUsername"));
        assertEquals("NewUsername", user.getUsername());

        assertTrue(user.setUserType("guest"));
        assertEquals(UserType.GUEST, user.getUserType());
    }

    @Test
    public void testEdgeCases() {
        // Full Name Edge Case: Invalid characters
        assertThrows(IllegalArgumentException.class, () -> user.setFullName("123 123"));

        // UserID Edge Case: Negative value
        assertThrows(IllegalArgumentException.class, () -> user.setUserID(-5));

        // Password Edge Case: No number or capital letter
        assertThrows(IllegalArgumentException.class, () -> user.setPassword("weakpass"));

        // Email Address Edge Case: Invalid format
        assertThrows(IllegalArgumentException.class, () -> user.setEmailAddress("invalid-email"));

        // Phone Number Edge Case: Non-digit characters
        assertThrows(IllegalArgumentException.class, () -> user.setPhoneNumber("123abc4567"));

        // Phone Number Edge Case: Less than 10 digits
        assertThrows(IllegalArgumentException.class, () -> user.setPhoneNumber("12345"));

        // UserType Edge Case: Invalid type
        assertThrows(IllegalArgumentException.class, () -> user.setUserType("invalid"));
    }
}
