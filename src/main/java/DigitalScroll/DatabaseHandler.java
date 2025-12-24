package DigitalScroll;

import java.io.*;
import java.util.ArrayList;
import java.nio.file.Files;
import java.util.List;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Random;



public class DatabaseHandler {
    private List<FileID> files;
    UserInfo loggedInUser;
    private int currentFileID = 1;

    private String DATABASE_PATH = "FileDatabase.json";
    int timer;
    int uploadCount = 0;

    public DatabaseHandler(List<FileID> files, UserInfo loggedInUser, String DATABASE_PATH, int uploadCount) {
        this.files = files;
        this.loggedInUser = loggedInUser;
        this.DATABASE_PATH = DATABASE_PATH;
        this.uploadCount = uploadCount;
    }

    public void setUploadCount(int uploadCount) {
        this.uploadCount = uploadCount;
    }

    public int getUploadCount() { return uploadCount; }

    public void setTimer(int timer) {
        this.timer = timer;
    }

    public int getTimer() {
        return timer;
    }

    public boolean uploadFile(String filePath, String libraryPath) {
        boolean success = false;
        if (files.isEmpty()) {
            currentFileID = 1;
        } else {
            currentFileID = files.get(files.size() - 1).getIdNo() + 1;
        }
        File textFile = new File(filePath);
        String newFilename =  textFile.getName().replace(".txt", ".bin");
        if (textFile.exists()) {
            File uploadsDir = new File(libraryPath);
            if (!uploadsDir.exists()) {
                uploadsDir.mkdir();
            }
            File destinationFile = new File(uploadsDir, newFilename);
            if (destinationFile.exists()) {
                System.out.println("A file with the name '" + textFile.getName() + "' already exists. Upload rejected.");
                return false;
            }
            try (FileInputStream fis = new FileInputStream(textFile);
                 FileOutputStream fos = new FileOutputStream(new File(libraryPath, newFilename))) {

                // Write the content of the text file as raw bytes to the binary file
                int bytesRead;
                while ((bytesRead = fis.read()) != -1) {
                    String binaryStr =
                            String.format("%8s", Integer.toBinaryString(bytesRead)).replace(' ', '0');
                    fos.write(binaryStr.getBytes());
                }

                System.out.println("Text file uploaded successfully as binary: " + newFilename);
                uploadCount = uploadCount + 1;

                int currUserId = loggedInUser.getUserID();
                String uploadDate = getCurrDate();
                int downloadCount = 0;

                FileID newFile = new FileID(currentFileID, newFilename,
                        loggedInUser.getUsername(), currUserId, uploadDate, downloadCount);
                files.add(newFile);
                success = true;

            } catch (IOException e) {
                System.out.println("File upload failed: " + e.getMessage());
            }
        } else {
            System.out.println("The file does not exist in the specified path.");
        }
        return success;
    }

public String[] UpdateFile(String fileName, String newPath, String libraryPath){
        int id = findFileUserId(fileName);
        String[] out = new String[2];
        if(fileName != null){
            if(fileName.contains(".bin")) {
                for (FileID file : files) {
                    if (file.getUserID() == id) {
                        if (file.getFileName().equals(fileName)) {
                            File textFile = new File(newPath);
                            String newFilename =  textFile.getName().replace(".txt", ".bin");
                            if (textFile.exists()) {
                                File uploadsDir = new File(libraryPath);
                                if (!uploadsDir.exists()) {
                                    uploadsDir.mkdir();
                                }
                                File destinationFile = new File(uploadsDir, newFilename);
                                try (FileInputStream fis = new FileInputStream(textFile);
                                     FileOutputStream fos = new FileOutputStream(new File(libraryPath, newFilename))) {

                                    // Write the content of the text file as raw bytes to the binary file
                                    int bytesRead;
                                    while ((bytesRead = fis.read()) != -1) {
                                        String binaryStr =
                                                String.format("%8s", Integer.toBinaryString(bytesRead)).replace(' ', '0');
                                        fos.write(binaryStr.getBytes());
                                    }

                                    File origFile = new File(libraryPath, fileName);
                                    origFile.delete();
                                    file.setFileName(newFilename);
                                    out[0] = "true";
                                    out[1] = "Text file updated successfully as binary: " + fileName;
                                    return out;

                                } catch (IOException e) {
                                    out[0] = "false";
                                    out[1] = "File update failed: " + e.getMessage();
                                    return out;
                                }
                            }
                            else {
                                out[0] = "false";
                                out[1] = "The file does not exist in the specified path.";
                                return out;
                            }
                        }
                    }
                }

                out[0] = "false";
                out[1] = "You are not the owner of this file. You can only change filenames for the files listed above.";
                return out;


            }
            out[0] = "false";
            out[1] = "Please add the '.bin' extension to the original filename.";
            return out;

        }
        out[0] = "false";
        out[1] = "The original or the updated name provided for the file cannot be null.";
        return out;

    }

    public String getCurrDate() {
        DateFormat formatter = new SimpleDateFormat("dd/MM/yy");
        Calendar obj = Calendar.getInstance();
        String date = formatter.format(obj.getTime());
        return date;
    }

    public void downloadFile(String fileName, String downloadPath, String libraryPath) {
        // File to be downloaded (binary format)
        File sourceFile = new File(libraryPath, fileName + ".bin");
        if (sourceFile.exists()) {
            File destinationFile = new File(downloadPath, fileName);

            if (destinationFile.exists()) {
                System.out.println("A file with the same name already exists at the destination.");
                return;
            }
            try (FileInputStream fis = new FileInputStream(sourceFile);
                 FileWriter writer = new FileWriter(destinationFile+ ".txt")) {

                byte[] buffer = new byte[8];  // We are reading 8-bit chunks (1 byte)
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    // Convert 8-bit binary string back to a character
                    String binaryStr = new String(buffer, 0, bytesRead);  // Convert bytes to a string (binary representation)
                    int charCode = Integer.parseInt(binaryStr, 2);  // Parse the binary string to an integer (ASCII code)
                    writer.write((char) charCode);  // Write the corresponding character to the text file
                }

                System.out.println("Binary file downloaded successfully as text: " + fileName);
                incrementDownloadCount(fileName);

            } catch (IOException e) {
                System.out.println("File download failed: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Error converting binary to character: " + e.getMessage());
            }
        } else {
            System.out.println("The file does not exist in the library.");
        }
    }

    private int findFileUserId(String fileName) {
        int UserID = 0;
        for (FileID file : files) {
            if (fileName.equals(file.getFileName())) {
                UserID =  file.getUserID();
            }
        }
        return UserID;
    }

    public List<FileID> findFilesByUserId(int userId) {
        List<FileID> matchingFiles = new ArrayList<>();
        for (FileID file : files) {
            if (file.getUserID() == userId) {
                matchingFiles.add(file);
            }
        }
        return matchingFiles;
    }

    public List<FileID> findFilesByName(String fileName) {
        List<FileID> matchingFiles = new ArrayList<>();
        for (FileID file : files) {
            if (file.getFileName().toLowerCase().contains(fileName.toLowerCase())) {
                matchingFiles.add(file);
            }
        }
        return matchingFiles;
    }

    public List<FileID> findFilesByDate(String uploadDate) {
        List<FileID> matchingFiles = new ArrayList<>();
        for (FileID file : files) {
            if (file.getUploadDate().equals(uploadDate)) {
                matchingFiles.add(file);
            }
        }
        return matchingFiles;
    }

    public List<FileID> searchFiles(Integer userId, Integer scrollId, String name, String uploadDate) {
        List<FileID> result = new ArrayList<>();

        if (scrollId != null) {
            // find by scroll id
            FileID file = fileToFind(scrollId);
            if (file != null) {
                result.add(file);
            }
        } else if (userId != null) {
            // find by user id
            result.addAll(findFilesByUserId(userId));
        } else if (name != null && !name.isEmpty()) {
            // find by file name
            result.addAll(findFilesByName(name));
        } else if (uploadDate != null && !uploadDate.isEmpty()) {
            // find by upload date
            result.addAll(findFilesByDate(uploadDate));
        }

        return result;
    }
    public int getTotalFileID() {
        return files.size();
    }

    private void incrementDownloadCount(String fileName) {
        fileName = fileName.concat(".bin");
        for (FileID file : files) {
            if (file.getFileName().equals(fileName)) {
                file.setDownloadCount(file.getDownloadCount() + 1);
                break;
            }
        }
    }

    public void listFiles() {
        for (int i = 0; i < files.size(); i++) {
            System.out.println(files.get(i).toString());
        }
    }

    public FileID fileToFind(int id) {
        for (int i = 0; i < files.size(); i++) {
            if (files.get(i).getIdNo() == id)  {
                return files.get(i);
            }
        }
        return null;
    }


    public void removeFile(int id, String libraryPath) {
        listFiles();
        FileID fileId = fileToFind(id);
        String fileName = fileId.getFileName();
        if (fileId != null) {
            if (fileId.getUsername().equals(loggedInUser.getUsername())) {
                File file = new File(libraryPath + "/" + fileName);
                if (file.exists()) {
                    if (file.delete()) {
                        System.out.println("The file has been deleted.");
                    } else {
                        System.out.println("File exists but deletion failed.");
                    }
                } else {
                    System.out.println("The file does not exist at the database.");
                }
                files.remove(fileId);
            } else {
                System.out.println("The file does not belong to the user");
            }
        } else {
            System.out.println("The file does not exist at the database.");
        }

    }

    public void previewFile(String fileName, String libraryPath) {
        File sourceFile = new File(libraryPath, fileName + ".bin");

        if (!sourceFile.exists()) {
            System.out.println("File does not exist.");
            return;
        }

        try (FileInputStream fis = new FileInputStream(sourceFile)) {

            byte[] buffer = new byte[8];  // We are reading 8-bit chunks (1 byte)
            int bytesRead;
            StringBuilder output = new StringBuilder();  // To store the result as a string
            int lineCount = 0;  // Counter for the number of lines printed

            while ((bytesRead = fis.read(buffer)) != -1) {
                // Convert bytes read to a binary string
                String binaryStr = new String(buffer, 0, bytesRead);  // Convert bytes to a string (binary representation)
                int charCode = Integer.parseInt(binaryStr, 2);  // Parse the binary string to an integer (ASCII code)
                output.append((char) charCode);  // Append the corresponding character to the output string
                char character = (char) charCode;

                if (character == '\n') {
                    lineCount++;
                    if (lineCount >= 5) {  // Stop after 5 lines
                        break;
                    }
                }
            }

            // Print the result to console
            System.out.println(output.toString());

        } catch (IOException e) {
            System.out.println("File download failed: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error converting binary to character: " + e.getMessage());
        }

    }

    public void scrollOfTheDay(String libraryPath) {
        if (files.isEmpty()) {
            System.out.println("Upload a scroll to see \"Scroll Of The Day\" !");
            return;
        }

        Random random = new Random();
        int randomIndex = random.nextInt(files.size()); // Get a random index
        String SOD = removeBinExtension(files.get(randomIndex).getFileName());
        System.out.println("Scroll of The Day: " + SOD);
        previewFile(SOD, libraryPath);

    }

    public static String removeBinExtension(String str) {
        if (str != null && str.endsWith(".bin")) {
            return str.substring(0, str.length() - 4); // Remove last 4 characters
        }
        return str; // Return original string if it doesn't end with .bin
    }

    public boolean fileExists(String fileName, String libraryPath) {
        File sourceFile = new File(libraryPath, fileName + ".bin");

        if (!sourceFile.exists()) {
            return false;
        }
        return true;
    }

}
