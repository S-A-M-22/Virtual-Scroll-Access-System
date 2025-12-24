package test;

import DigitalScroll.DatabaseHandler;
import DigitalScroll.FileID;
import DigitalScroll.Main;
import DigitalScroll.UserInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Sprint1_Acceptance {

    private DatabaseHandler databaseHandler;
    private List<FileID> files;
    private UserInfo loggedInUser;
    private static final String LIBRARY_NAME = "Library_Test";
    private static final String DATABASE_PATH = "Database_test.json";
    int uploadCount = 0;

    @BeforeEach
    public void setUp() throws IOException {
        List<Object> database = Main.loadFileDatabase(DATABASE_PATH);
        uploadCount = (int) database.get(0);
        files = (List<FileID>) database.get(database.size() - 1);
        loggedInUser = new UserInfo("user1", 1, "Testpassword123",
                "test@email.com", "1234567890" , "test"); // Assuming "user1" has a user ID of 1
        databaseHandler = new DatabaseHandler(files, loggedInUser, DATABASE_PATH, uploadCount);

        File uploadsDir = new File(LIBRARY_NAME);
        if (!uploadsDir.exists()) {
            uploadsDir.mkdir();
        }
    }

    @AfterEach
    public void tearDown() {
        File uploadsDir = new File(LIBRARY_NAME);
        if (uploadsDir.exists()) {
            for (File file : uploadsDir.listFiles()) {
                file.delete();
            }
            uploadsDir.delete();
        }
        File databaseTest = new File(DATABASE_PATH);
        if (databaseTest.exists()) {
            databaseTest.delete();
        }
    }

    @Test
    public void testUploadFile() throws IOException {
        File tempFile = File.createTempFile("testUpload", ".txt");

        databaseHandler.uploadFile(tempFile.getAbsolutePath(), LIBRARY_NAME);

        File uploadedFile = new File(LIBRARY_NAME + "/" + tempFile.getName().replace("txt", "bin"));
        assertTrue(uploadedFile.exists(), "The file should be uploaded to the Library_Test directory.");
        Main.saveFileDatabase(DATABASE_PATH, databaseHandler);

        assertEquals(1, files.size(), "There should be one file in the list.");
        assertEquals(tempFile.getName().replace("txt","bin"), files.get(0).getFileName(), "The uploaded file name should match.");
        assertEquals(loggedInUser.getUsername(), files.get(0).getUsername(), "The logged-in user should be the file owner.");
        assertEquals(loggedInUser.getUserID(), files.get(0).getUserID(), "The file should be associated with the correct user ID.");
    }

    @Test
    public void testListFiles() throws IOException {
        // Upload two files
        File tempFile1 = File.createTempFile("testFile1", ".txt");
        File tempFile2 = File.createTempFile("testFile2", ".txt");

        databaseHandler.uploadFile(tempFile1.getAbsolutePath(), LIBRARY_NAME);
        databaseHandler.uploadFile(tempFile2.getAbsolutePath(), LIBRARY_NAME);

        // Capture the list output
        List<FileID> uploadedFiles = files;
        assertEquals(2, uploadedFiles.size(), "Two files should be in the list.");
        String newFilename1 = tempFile1.getName().replace("txt", "bin");
        String newFilename2 = tempFile2.getName().replace("txt", "bin");
        assertEquals(newFilename1, uploadedFiles.get(0).getFileName(), "First file should be testFile1.txt.");
        assertEquals(newFilename2, uploadedFiles.get(1).getFileName(), "Second file should be testFile2.txt.");
    }

    @Test
    public void testRemoveFile() throws IOException {
        File tempFile = File.createTempFile("testRemove", ".txt");
        databaseHandler.uploadFile(tempFile.getAbsolutePath(), LIBRARY_NAME);
        String newFilename1 = tempFile.getName().replace("txt", "bin");
        assertTrue(new File(LIBRARY_NAME + "/" + newFilename1).exists(), "The file should be uploaded.");
        System.out.println(loggedInUser.getUsername());
        FileID fileToRemove = files.get(0);
        System.out.println(fileToRemove.getIdNo());
        databaseHandler.removeFile(fileToRemove.getIdNo(), LIBRARY_NAME);
        assertFalse(new File(LIBRARY_NAME + "/" + newFilename1) .exists(), "The file should be deleted from the directory.");
        assertTrue(files.isEmpty(), "The file should be removed from the internal list.");
    }

    @Test
    public void testRemoveFileByOtherUser() throws IOException {
        File tempFile = File.createTempFile("testRemoveOtherUser", ".txt");
        databaseHandler.uploadFile(tempFile.getAbsolutePath(), LIBRARY_NAME);
        String newFilename1 = tempFile.getName().replace("txt", "bin");
        UserInfo otherUser = new UserInfo("testUser", 2, "Testpassword123",
                "test@email.com", "1234567890" , "test2"); // "user2" with a different user ID
        DatabaseHandler otherUserHandler = new DatabaseHandler(files, otherUser, DATABASE_PATH, uploadCount);

        FileID fileToRemove = files.get(0);
        otherUserHandler.removeFile(fileToRemove.getIdNo(), LIBRARY_NAME);

        assertTrue(new File(LIBRARY_NAME + "/"
                + newFilename1).exists(), "The file should not be deleted by another user.");
        assertFalse(files.isEmpty(), "The file should still exist in the list.");
        assertEquals(loggedInUser.getUsername(), files.get(0).getUsername(), "The file should still belong to the original user.");
    }
}

