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
import java.text.SimpleDateFormat;
import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.*;

public class DownloadAndViewstatsTest {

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
    public void testUploadFile() {
        String filePath = "test.txt";

        // Create a dummy text file to upload
        createTestFile(filePath);

        // Upload the file
        dbHandler.uploadFile(filePath, libraryPath);

        // Verify that the upload count increased
        assertEquals(1, dbHandler.getUploadCount());

        // Check if the file was added to the list and exists in the library
        assertEquals(1, fileList.size());
        File uploadedFile = new File(libraryPath, "test.bin");
        assertTrue(uploadedFile.exists());
    }

    @Test
    public void testDownloadFile() {
        // Upload a file first
        String filePath = "test.txt";
        createTestFile(filePath);
        dbHandler.uploadFile(filePath, libraryPath);

        // Now test the download functionality
        dbHandler.downloadFile("test", downloadPath, libraryPath);

        // Verify that the download count increased
        assertEquals(1, fileList.get(0).getDownloadCount());

        // Check if the downloaded file exists
        File downloadedFile = new File(downloadPath, "test.txt");
        assertTrue(downloadedFile.exists());
    }

    @Test
    public void testIncrementDownloadCount() {
        // Upload a file first
        String filePath = "test.txt";
        createTestFile(filePath);
        dbHandler.uploadFile(filePath, libraryPath);

        // Simulate a download
        dbHandler.downloadFile("test", downloadPath, libraryPath);

        // Check that the download count incremented
        FileID uploadedFile = fileList.get(0);
        assertEquals(1, uploadedFile.getDownloadCount());

        // Simulate another download
        dbHandler.downloadFile("test", downloadPath, libraryPath);

        // Verify the count incremented again
        assertEquals(2, uploadedFile.getDownloadCount());
    }

    @Test
    public void testGetCurrDate() {
        // Get the current date from DatabaseHandler
        String actualDate = dbHandler.getCurrDate();

        // Get the current date using the same format
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yy");
        Calendar calendar = Calendar.getInstance();
        String expectedDate = formatter.format(calendar.getTime());

        // Assert that both dates match
        assertEquals(expectedDate, actualDate);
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
