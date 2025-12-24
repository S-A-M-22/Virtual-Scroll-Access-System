package test;

import DigitalScroll.AdminHandler;
import DigitalScroll.UserInformationInterface;
import DigitalScroll.DatabaseHandler;
import DigitalScroll.UserInfo;
import DigitalScroll.FileID;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class AdminHandlerTest {

    @Test
    public void testPrintAllUsers_EmptyList() {
        List<UserInfo> emptyList = new ArrayList<>();
        assertDoesNotThrow(() -> AdminHandler.printAllUsers(emptyList));
    }


    @Test
    public void testPrintAllUsers_ValidUsers() {
        List<UserInfo> userList = new ArrayList<>();
        userList.add(new UserInfo("John Doe", 1, "john.doe@example.com", "123-456-7890", "johndoe", "admin"));
        userList.add(new UserInfo("Jane Smith", 2, "jane.smith@example.com", "098-765-4321", "janesmith", "user"));

        assertDoesNotThrow(() -> AdminHandler.printAllUsers(userList));
    }

    @Test
    public void testAddUser_Success() {
        // Simulating valid user inputs through the Scanner
        String input = "123\nJohn Doe\njohn.doe@example.com\n1234567890\njohndoe\npassword123\nadmin\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        // Creating a mock implementation of UserInformationInterface
        List<UserInfo> userList = new ArrayList<>();
        userList.add(new UserInfo("John Doe", 1, "john.doe@example.com", "123-456-7890", "johndoe", "admin"));
        userList.add(new UserInfo("Jane Smith", 2, "jane.smith@example.com", "098-765-4321", "janesmith", "user"));
        UserInformationInterface mockUII = new UserInformationInterface(userList) {
            @Override
            public boolean adminAddUser(String fullName, int userID, String username, String password, String emailAddress, String phoneNumber, String userType) {
                // Simulating a successful user addition
                return true;
            }
        };

        assertTrue(AdminHandler.addUser(mockUII));
    }


    @Test
    public void testRemoveUser_Success() {
        // Simulating valid user input for userID
        String input = "123\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        // Creating a mock implementation of UserInformationInterface
        List<UserInfo> userList = new ArrayList<>();
        userList.add(new UserInfo("John Doe", 1, "john.doe@example.com", "123-456-7890", "johndoe", "admin"));
        userList.add(new UserInfo("Jane Smith", 2, "jane.smith@example.com", "098-765-4321", "janesmith", "user"));
        UserInformationInterface mockUII = new UserInformationInterface(userList) {
            @Override
            public boolean removeUserByID(int userID) {
                // Simulating a successful user removal
                return true;
            }
        };

        // Testing if the user was successfully removed
        assertTrue(AdminHandler.removeUser(mockUII));
    }

    @Test
    public void testRemoveUser_InvalidUserID() {
        // Simulating invalid user input for userID (non-integer)
        String input = "abc\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        List<UserInfo> userList = new ArrayList<>();
        userList.add(new UserInfo("John Doe", 1, "john.doe@example.com", "123-456-7890", "johndoe", "admin"));
        userList.add(new UserInfo("Jane Smith", 2, "jane.smith@example.com", "098-765-4321", "janesmith", "user"));
        UserInformationInterface mockUII = new UserInformationInterface(userList) {
            @Override
            public boolean removeUserByID(int userID) {
                return false;
            }
        };

        // Testing that the method handles invalid user ID and returns false
        assertFalse(AdminHandler.removeUser(mockUII));
    }

    @Test
    public void testRemoveUser_UserNotRemoved() {
        // Simulating valid user input for userID
        String input = "123\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        List<UserInfo> userList = new ArrayList<>();
        userList.add(new UserInfo("John Doe", 1, "john.doe@example.com", "123-456-7890", "johndoe", "admin"));
        userList.add(new UserInfo("Jane Smith", 2, "jane.smith@example.com", "098-765-4321", "janesmith", "user"));
        UserInformationInterface mockUII = new UserInformationInterface(userList) {
            @Override
            public boolean removeUserByID(int userID) {
                // Simulating failure to remove the user
                return false;
            }
        };

        // Testing if the user removal failed
        assertFalse(AdminHandler.removeUser(mockUII));

    }

    @Test
    public void testViewStats_WithFiles() {
        // Create a DatabaseHandler with 5 uploads

        // Creating a list of FileID objects
        List<FileID> fileList = new ArrayList<>();
        fileList.add(new FileID(101, "scroll1.txt", "user1", 1001, "2024-01-01", 10));
        fileList.add(new FileID(102, "scroll2.txt", "user2", 1002, "2024-01-02", 15));
        DatabaseHandler handler = new DatabaseHandler(fileList, null, null, 1);

        // Ensure the method processes correctly
        assertDoesNotThrow(() -> AdminHandler.viewStats(handler, fileList));
    }


}