package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import DigitalScroll.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserInformationInterfaceTest {

    private List<UserInfo> users;
    private UserInformationInterface userInterface;

    @BeforeEach
    public void setUp() {
        users = new ArrayList<>();
        userInterface = new UserInformationInterface(users);

        // Add a sample user to the list for testing
        UserInfo existingUser = new UserInfo("John Doe", 1, "Password1",
                "john@example.com", "0123456789", "johndoe");
        existingUser.setUserType("admin");
        users.add(existingUser);
    }

    @Test
    public void testRegister_NewUserSuccess() {
        boolean result = userInterface.register("Jane Doe", 2, "janedoe",
                "Password2", "jane@example.com", "0987654321");
        assertTrue(result);
        assertEquals(2, users.size());

        UserInfo newUser = users.get(1);
        assertEquals("Jane Doe", newUser.getFullName());
        assertEquals(2, newUser.getUserID());
        assertEquals("janedoe", newUser.getUsername());
        assertEquals("Password2", newUser.getPassword());
    }

    @Test
    public void testRegister_UsernameAlreadyExists() {
        boolean result = userInterface.register("Duplicate User", 2, "johndoe",
                "Password2", "dup@example.com", "0987654321");
        assertFalse(result);
        assertEquals(1, users.size());
    }

    @Test
    public void testRegister_UserIDAlreadyExists() {
        boolean result = userInterface.register("Duplicate User", 1, "newuser",
                "Password2", "dup@example.com", "0987654321");
        assertFalse(result);
        assertEquals(1, users.size());
    }

    @Test
    public void testLogin_SuccessfulLogin() {
        boolean result = userInterface.login("johndoe", "Password1");
        assertTrue(result);

        UserInfo currentUser = UserInformationInterface.getUserInfo();
        assertNotNull(currentUser);
        assertEquals("johndoe", currentUser.getUsername());
    }

    @Test
    public void testLogin_IncorrectPassword() {
        boolean result = userInterface.login("johndoe", "WrongPassword");
        assertFalse(result);

        UserInfo currentUser = UserInformationInterface.getUserInfo();
        assertNull(currentUser);
    }

    @Test
    public void testLogin_UsernameNotFound() {
        boolean result = userInterface.login("nonexistent", "Password1");
        assertFalse(result);

        UserInfo currentUser = UserInformationInterface.getUserInfo();
        assertNull(currentUser);
    }

    @Test
    public void testFindUser_UserExists() {
        UserInfo foundUser = UserInformationInterface.findUser(1);
        assertNotNull(foundUser);
        assertEquals("johndoe", foundUser.getUsername());
    }

    @Test
    public void testFindUser_UserDoesNotExist() {
        UserInfo foundUser = UserInformationInterface.findUser(99);
        assertNull(foundUser);
    }

    @Test
    public void testGetUserList() {
        List<UserInfo> retrievedUsers = UserInformationInterface.getUserList();
        assertNotNull(retrievedUsers);
        assertEquals(1, retrievedUsers.size());
    }

    @Test
    public void testAdminAddUser_Success() {
        boolean result = userInterface.adminAddUser("Jane Doe", 2, "janedoe",
                "Password2", "jane@example.com", "0987654321", "admin");
        assertTrue(result);
        assertEquals(2, users.size());

        UserInfo newUser = users.get(1);
        assertEquals("Jane Doe", newUser.getFullName());
        assertEquals(2, newUser.getUserID());
        assertEquals("janedoe", newUser.getUsername());
        assertEquals("Password2", newUser.getPassword());
        assertEquals(UserType.ADMIN, newUser.getUserType());
    }

    @Test
    public void testAdminAddUser_UsernameAlreadyExists() {
        boolean result = userInterface.adminAddUser("Duplicate User", 3, "johndoe",
                "Password3", "dup@example.com", "1234567890", "normal");
        assertFalse(result);
        assertEquals(1, users.size());
    }

    @Test
    public void testAdminAddUser_UserIDAlreadyExists() {
        boolean result = userInterface.adminAddUser("Duplicate User", 1, "newuser",
                "Password3", "dup@example.com", "1234567890", "normal");
        assertFalse(result);
        assertEquals(1, users.size());
    }

    @Test
    public void testRemoveUserByID_Success() {
        boolean result = userInterface.removeUserByID(1);
        assertTrue(result);
        assertEquals(0, users.size());
    }

    @Test
    public void testRemoveUserByID_UserDoesNotExist() {
        boolean result = userInterface.removeUserByID(99);
        assertFalse(result);
        assertEquals(1, users.size());
    }
}

