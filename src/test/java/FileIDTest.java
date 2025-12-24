package test;

import DigitalScroll.FileID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FileIDTest {
    FileID fi;

    @BeforeEach
    public void setup() {
        String username = "TestUser";
        int id = 1;
        String filename = "TestFile";
        int userID = 123;
        String uploadDate = "20/10/2024";
        int downloadCount = 0;
        fi = new FileID(id, filename, username, userID, uploadDate, downloadCount);
    }

    @Test
    public void testSetterAndGetter() {
        // Test getters
        assertEquals(1, fi.getIdNo());
        assertEquals("TestFile", fi.getFileName());
        assertEquals("TestUser", fi.getUsername());
        assertEquals(123, fi.getUserID());
        assertEquals("20/10/2024", fi.getUploadDate());
        assertEquals(0, fi.getDownloadCount());

        // Test setters with valid values
        fi.setIdNo(2);
        fi.setFileName("NewFile");
        fi.setUsername("NewUser");
        fi.setUserID(456);
        fi.setUploadDate("21/10/2024");
        fi.setDownloadCount(5);

        assertEquals(2, fi.getIdNo());
        assertEquals("NewFile", fi.getFileName());
        assertEquals("NewUser", fi.getUsername());
        assertEquals(456, fi.getUserID());
        assertEquals("21/10/2024", fi.getUploadDate());
        assertEquals(5, fi.getDownloadCount());
    }

    @Test
    public void testInvalidValues() {
        // Test setting invalid ID numbers
        assertThrows(IllegalArgumentException.class, () -> fi.setIdNo(-1), "IdNo must be between 0 and 1000000");
        assertThrows(IllegalArgumentException.class, () -> fi.setIdNo(1000001), "IdNo must be between 0 and 1000000");

        // Test setting invalid User IDs
        assertThrows(IllegalArgumentException.class, () -> fi.setUserID(-1), "UserID must be between 0 and 1000000");
        assertThrows(IllegalArgumentException.class, () -> fi.setUserID(1000001), "UserID must be between 0 and 1000000");

        // Test setting empty and null values for filenames
        assertThrows(IllegalArgumentException.class, () -> fi.setFileName(""), "FileName cannot be empty");
        assertThrows(IllegalArgumentException.class, () -> fi.setFileName(null), "FileName cannot be empty");

        // Test setting null value for username
        assertThrows(IllegalArgumentException.class, () -> fi.setUsername(null), "UserName cannot be empty");

        // Test setting empty and null values for upload dates
        assertThrows(IllegalArgumentException.class, () -> fi.setUploadDate(""), "UploadDate cannot be empty");
        assertThrows(IllegalArgumentException.class, () -> fi.setUploadDate(null), "UploadDate cannot be empty");

        // Test setting negative download count
        assertThrows(IllegalArgumentException.class, () -> fi.setDownloadCount(-1), "DownloadCount can't be negative");
    }

    @Test
    public void edgeCaseTest() {
        // Test with edge case values for ID
        fi.setIdNo(0);
        assertEquals(0, fi.getIdNo(), "IdNo should be 0.");

        fi.setIdNo(999999);
        assertEquals(999999, fi.getIdNo(), "IdNo should be 999999.");

        // Test with edge case values for UserID
        fi.setUserID(0);
        assertEquals(0, fi.getUserID(), "UserID should be 0.");

        fi.setUserID(999999);
        assertEquals(999999, fi.getUserID(), "UserID should be 999999.");

        // Test with edge case values for download count
        fi.setDownloadCount(0);
        assertEquals(0, fi.getDownloadCount(), "DownloadCount should be 0.");

        fi.setDownloadCount(100);
        assertEquals(100, fi.getDownloadCount(), "DownloadCount should be 100.");
    }
}
