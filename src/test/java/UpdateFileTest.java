package test;

import DigitalScroll.DatabaseHandler;
import DigitalScroll.FileID;
import DigitalScroll.UserInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UpdateFileTest {

    private DatabaseHandler dbHandler;
    private List<FileID> fileList;
    private UserInfo mockUser;
    private String libraryPath = "testLibrary";
    private String downloadPath = "testDownloads";

    @BeforeEach
    public void setUp() {
        // Create a mock user
        mockUser = new UserInfo("Test Name", 1, "Password123", "test@test.com",
                "123456789", "test");
        mockUser.setUserType("normal");

        // Initialize file list
        fileList = new ArrayList<>();

        // Create an instance of DatabaseHandler with test parameters
        dbHandler = new DatabaseHandler(fileList, mockUser, "FileDatabaseTest.json", 0);

        // Create directories for the test
        new File(libraryPath).mkdir();
        new File(downloadPath).mkdir();
    }

    @Test
    public void testUpdateSucess() {
        String filePath = "test.txt";
        String filePath2 = "test2.txt";

        // Create a dummy text file to update
        createTestFile(filePath);
        createTestFile(filePath2);

        // Update the file
        dbHandler.uploadFile(filePath, libraryPath);
        String[] results = dbHandler.UpdateFile(filePath.replace(".txt", ".bin"),filePath2, libraryPath);

        // Verify that the update was successful
        assertEquals("true", results[0]);
        assertEquals("Text file updated successfully as binary: test.bin", results[1]);

        // Check if the updated file exists in the library
        assertEquals(1, fileList.size());
        File uploadedFile = new File(libraryPath, "test2.bin");
        assertTrue(uploadedFile.exists());
    }

    @Test
    public void testUpdateFileNotExist() {
        // Upload a file first
        String filePath = "notOwner.txt";
        String filePath2 = "test2.txt";

        // Create a dummy text file to update
        createTestFile(filePath);

        // Update the file
        String[] results = dbHandler.UpdateFile(filePath.replace(".txt", ".bin"),filePath2, libraryPath);

        // Verify that update fails due to not being owner of the original file
        assertEquals("false", results[0]);
        assertEquals("You are not the owner of this file. You can only change filenames for the files listed above.", results[1]);

    }

    @Test
    public void testUpdateNewFileNotExist() {
        // Upload a file first
        String filePath = "test.txt";
        String newFilePath = "notexist.txt";

        // Create a dummy text file to update
        createTestFile(filePath);

        // Upload the initial file
        dbHandler.uploadFile(filePath, libraryPath);

        // Attempt to update with a new file that doesn't exist
        String[] results = dbHandler.UpdateFile(filePath.replace(".txt", ".bin"), newFilePath, libraryPath);

        // Verify that the update failed due to the new file not existing
        assertEquals("false", results[0]);
        assertEquals("The file does not exist in the specified path.", results[1]);
    }

    // Helper method to create a test file
    @Test
    public void testUpdateFileNameWithoutBinExtension() {
        // Upload a file first
        String filePath = "test.txt";
        String newFilePath = "notexist.txt";

        // Create a dummy text file to update
        createTestFile(filePath);

        // Upload the initial file
        dbHandler.uploadFile(filePath, libraryPath);

        // Attempt to update with a new file that doesn't exist
        String[] results = dbHandler.UpdateFile("test", newFilePath, libraryPath);

        // Verify that the update failed due to the new file not existing
        assertEquals("false", results[0]);
        assertEquals("Please add the '.bin' extension to the original filename.", results[1]);

    }


    // Helper method to create a test file
    private void createTestFile(String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("This is a test file.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterEach
    public void tearDown() {
        // Clean up test files and directories after tests
        File file = new File("test.txt");
        if (file.exists()) {
            file.delete();
        }

        File binFile = new File(libraryPath, "test.bin");
        if (binFile.exists()) {
            binFile.delete();
        }

        File downloadedFile = new File(downloadPath, "test.txt");
        if (downloadedFile.exists()) {
            downloadedFile.delete();
        }
    }
}
