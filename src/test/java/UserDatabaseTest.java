package test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.json.JSONObject;
import org.json.JSONArray;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import DigitalScroll.UserInfo;
import DigitalScroll.UserDatabase;
import DigitalScroll.UserType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserDatabaseTest {

    private static final String TEST_DATABASE = "test_database.json";

    @BeforeEach
    public void setUp() throws Exception {
        // Create a test JSON file with some sample users
        JSONObject jsonObject = new JSONObject();
        JSONArray usersArray = new JSONArray();

        JSONObject user1 = new JSONObject();
        user1.put("fullName", "John Doe");
        user1.put("userID", 1);

        // Encode the password before storing in the test file
        Base64.Encoder enc = Base64.getEncoder();
        String encodedPassword1 = enc.encodeToString("Password1".getBytes());
        user1.put("password", encodedPassword1);
        user1.put("emailAddress", "john@example.com");
        user1.put("phoneNumber", "0123456789");
        user1.put("username", "johndoe");
        user1.put("type", "normal");

        JSONObject user2 = new JSONObject();
        String encodedPassword2 = enc.encodeToString("Password2".getBytes());
        user2.put("fullName", "Jane Doe");
        user2.put("userID", 2);
        user2.put("password", encodedPassword2);
        user2.put("emailAddress", "jane@example.com");
        user2.put("phoneNumber", "0987654321");
        user2.put("username", "janedoe");
        user2.put("type", "admin");

        usersArray.put(user1);
        usersArray.put(user2);

        jsonObject.put("users", usersArray);

        try (FileWriter file = new FileWriter(TEST_DATABASE)) {
            file.write(jsonObject.toString(4));
        }

        // Load the database
        UserDatabase.loadUserDatabase(TEST_DATABASE);
    }

    @AfterEach
    public void tearDown() throws Exception {
        // Clean up the test database file
        Files.deleteIfExists(Path.of(TEST_DATABASE));
    }

    @Test
    public void testLoadUserDatabase() {
        List<UserInfo> users = UserDatabase.getUserInfoList();
        assertEquals(2, users.size());

        UserInfo user1 = users.get(0);
        assertEquals("John Doe", user1.getFullName());
        assertEquals(1, user1.getUserID());

        // Check decoded password
        assertEquals("Password1", user1.getPassword());
        assertEquals("john@example.com", user1.getEmailAddress());
        assertEquals("0123456789", user1.getPhoneNumber());
        assertEquals("johndoe", user1.getUsername());
        assertEquals(UserType.NORMAL, user1.getUserType());

        UserInfo user2 = users.get(1);
        assertEquals("Jane Doe", user2.getFullName());
        assertEquals(2, user2.getUserID());

        // Check decoded password
        assertEquals("Password2", user2.getPassword());
        assertEquals("jane@example.com", user2.getEmailAddress());
        assertEquals("0987654321", user2.getPhoneNumber());
        assertEquals("janedoe", user2.getUsername());
        assertEquals(UserType.ADMIN, user2.getUserType());
    }

    @Test
    public void testSaveUserDatabase() throws IOException {
        // Save the current user database to the test file
        UserDatabase.saveUserDatabase(TEST_DATABASE);

        // Verify the content of the saved file
        String content = Files.readString(Path.of(TEST_DATABASE));
        JSONObject jsonObject = new JSONObject(content);
        JSONArray usersArray = jsonObject.getJSONArray("users");

        assertEquals(2, usersArray.length());

        JSONObject user1 = usersArray.getJSONObject(0);

        // Decode the Base64 password for verification
        Base64.Decoder dec = Base64.getDecoder();
        assertEquals("John Doe", user1.getString("fullName"));
        assertEquals(1, user1.getInt("userID"));
        assertEquals("Password1", new String(dec.decode(user1.getString("password"))));
        assertEquals("john@example.com", user1.getString("emailAddress"));
        assertEquals("0123456789", user1.getString("phoneNumber"));
        assertEquals("johndoe", user1.getString("username"));
        assertEquals("NORMAL", user1.getString("type"));

        JSONObject user2 = usersArray.getJSONObject(1);
        assertEquals("Jane Doe", user2.getString("fullName"));
        assertEquals(2, user2.getInt("userID"));
        assertEquals("Password2", new String(dec.decode(user2.getString("password"))));
        assertEquals("jane@example.com", user2.getString("emailAddress"));
        assertEquals("0987654321", user2.getString("phoneNumber"));
        assertEquals("janedoe", user2.getString("username"));
        assertEquals("ADMIN", user2.getString("type"));
    }

    @Test
    public void testDuplicateHandling() throws IOException {
        // Add a user with a duplicate username and ID
        UserInfo duplicateUser = new UserInfo("Duplicate", 1, "DuplicatePass",
                "dup@example.com", "1111111111", "johndoe");
        duplicateUser.setUserType("guest");
        UserDatabase.getUserInfoList().add(duplicateUser);

        // Save the user database and reload it
        UserDatabase.saveUserDatabase(TEST_DATABASE);
        UserDatabase.loadUserDatabase(TEST_DATABASE);

        // Verify that the duplicate user was not saved
        List<UserInfo> users = UserDatabase.getUserInfoList();
        assertEquals(2, users.size()); // Still only 2 users
        assertTrue(users.stream().noneMatch(u -> u.getFullName().equals("Duplicate")));
    }
}