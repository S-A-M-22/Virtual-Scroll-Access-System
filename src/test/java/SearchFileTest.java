package test;

import DigitalScroll.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SearchFileTest {
    private DatabaseHandler handler;

    @BeforeEach
    public void setUp() {
        // mock data
        List<FileID> mockFiles = new ArrayList<>();
        mockFiles.add(new FileID(1, "example1.bin", "userA", 100, "20/10/2024", 5));
        mockFiles.add(new FileID(2, "testFile.bin", "userB", 101, "21/10/2024", 2));
        mockFiles.add(new FileID(3, "sample.bin", "userA", 102, "22/10/2024", 7));

        UserInfo mockUser = new UserInfo(
                "John Doe",
                100,
                "password",
                "john@example.com",
                "0412345678",
                "john1"
        );
        mockUser.setUserType("admin");
        handler = new DatabaseHandler(mockFiles, mockUser, "FileDatabase.json", 0);
    }

    @Test
    public void testFindFilesByUserId() {
        // test a valid user ID
        List<FileID> files = handler.findFilesByUserId(100);
        assertEquals(1, files.size(), "Should find 1 file for user ID 100");

        // test a non-existent user ID
        files = handler.findFilesByUserId(9999);
        assertTrue(files.isEmpty(), "Should find no files for a non-existent user ID");

        // test a negative user ID
        files = handler.findFilesByUserId(-1);
        assertTrue(files.isEmpty(), "Should handle negative user ID gracefully by returning an empty list");
    }

    @Test
    public void testFindFilesByName() {
        // test exact name match
        List<FileID> files = handler.findFilesByName("example1");
        assertEquals(1, files.size(), "Should find 1 file containing 'example1'");

        // test non-matching file
        files = handler.findFilesByName("nonexistent");
        assertTrue(files.isEmpty(), "Should find no files with a non-matching name");

        // test case-insensitive search
        files = handler.findFilesByName("TestFile");
        assertEquals(1, files.size(), "Search should be case-insensitive and find 'testFile'");
    }

    @Test
    public void testFindFilesByDate() {
        // test valid matching date
        List<FileID> files = handler.findFilesByDate("20/10/2024");
        assertEquals(1, files.size(), "Should find 1 file for the date 20/10/2024");

        // test with non-matching date
        files = handler.findFilesByDate("25/10/2024");
        assertTrue(files.isEmpty(), "Should find no files for a date with no uploads");

        // test with invalid date format
        files = handler.findFilesByDate("invalid-date");
        assertTrue(files.isEmpty(), "Should handle invalid date formats gracefully by returning an empty list");
    }

    @Test
    public void testSearchFiles() {
        // test searching by user ID
        List<FileID> files = handler.searchFiles(100, null, null, null);
        assertEquals(1, files.size(), "Should find 1 file for user ID 100");

        // test searching by scroll ID
        files = handler.searchFiles(null, 1, null, null);
        assertEquals(1, files.size(), "Should find 1 file by scroll ID");

        // test searching by file name
        files = handler.searchFiles(null, null, "sample", null);
        assertEquals(1, files.size(), "Should find 1 file containing 'sample'");

        // test searching by upload date
        files = handler.searchFiles(null, null, null, "21/10/2024");
        assertEquals(1, files.size(), "Should find 1 file for the date 21/10/2024");

        // test with multiple invalid criteria
        files = handler.searchFiles(9999, null, "nonexistent", "invalid-date");
        assertTrue(files.isEmpty(), "Should find no files with invalid criteria");
    }

    @Test
    public void testFileToFind() {
        // test valid scroll id
        FileID file = handler.fileToFind(1);
        assertNotNull(file, "Should return a file for a valid scroll ID");
        assertEquals("example1.bin", file.getFileName(), "File name should match");

        // test non-existent scroll id
        file = handler.fileToFind(9999);
        assertNull(file, "Should return null for a non-existent file ID");

        // test negative scroll id
        file = handler.fileToFind(-1);
        assertNull(file, "Should return null for a negative scroll ID");
    }
}
