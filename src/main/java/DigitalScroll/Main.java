package DigitalScroll;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;


import javax.xml.crypto.Data;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class
Main {
    private static boolean isLoggedIn = false;  // Track if the user is logged in
    public static List<FileID> files;
    private static String loggedInUser;
    private static String DATABASE_PATH = "FileDatabase.json";
    private static String USERS_DB_PATH = "UserDatabase.json";
    private static UserInformationInterface userInformationInterface;
    private static UserInfo user;
    private static int timer;
    public static DatabaseHandler handler;
    private final static String LIBRARY_PATH = "File_library";

    public static void main(String[] args) throws InterruptedException {
        //default timer = 3
        timer = 3;

        Scanner scanner = new Scanner(System.in);

        int uploadCount = (int) loadFileDatabase(DATABASE_PATH).get(0);
        List<Object> databaseList = loadFileDatabase(DATABASE_PATH);
        files = (List<FileID>) databaseList.get(databaseList.size() - 1);
        UserDatabase.loadUserDatabase(USERS_DB_PATH);
        userInformationInterface =
                new UserInformationInterface(UserDatabase.getUserInfoList());

        while (!isLoggedIn) {
            System.out.print("Welcome to the Digital Scroll App!\n");
            System.out.print("Would you like to login, register, or continue (login as guest): ");
            String loginChoice = scanner.nextLine();
            switch (loginChoice.toLowerCase()) {
                case "login":
                    login(scanner);
                    break;
                case "register":
                    register(scanner);
                    break;
                case "continue":
                    loggedInUser = "guest";
                    user = new UserInfo(null, 0, null, null, null,
                            "guest");
                    user.setUserType("guest");
                    isLoggedIn = true;
                    break;
            }
        }
        handler = new DatabaseHandler(files,user,DATABASE_PATH, uploadCount);
        handler.scrollOfTheDay(LIBRARY_PATH);
        boolean running = true;

        while (running) {
            if (user.getUserType() == UserType.NORMAL || user.getUserType() == UserType.ADMIN) {
                handler.setTimer(5);
                if (user.getUserType() == UserType.ADMIN) {
                    adminMenu(scanner, handler);
                }
                if (user.getUserType() == UserType.NORMAL) {
                    userMenu(scanner, handler);
                }
                mainLoop(scanner, handler, LIBRARY_PATH);
            }
            if (user.getUserType() == UserType.GUEST) {
                System.out.println("Enter 'q' to exit");
                String exit = scanner.nextLine();
                handler.listFiles();
                if (exit.equalsIgnoreCase("q")) {
                    System.exit(0);
                }
            }
        }
    }

    private static void mainLoop(Scanner scanner, DatabaseHandler handler, String libraryPath) throws InterruptedException {
        boolean progRunning = true;

        while (progRunning) {
            printUserTypeDisplay();
            System.out.print("Please choose an option:\n");
            System.out.println("1. Upload a file");
            System.out.println("2. Remove a file");
            System.out.println("3. List files");
            System.out.println("4. Search for a file");
            System.out.println("5. Preview a file");
            System.out.println("6. Download a file");
            System.out.println("7. Update a file");
            System.out.println("8. Return to Main Menu");
            System.out.println("9. Exit");

            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid option number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println("Please enter a file path you wish to upload: :");
                    String filePath = scanner.nextLine();
                    handler.uploadFile(filePath, libraryPath);
                    saveFileDatabase(DATABASE_PATH, handler);
                    break;

                case 2:
                    handler.listFiles();
                    System.out.println("Please enter the id of the file you would like to remove:");
                    int id = Integer.parseInt(scanner.nextLine());
                    handler.removeFile(id, libraryPath);
                    saveFileDatabase(DATABASE_PATH, handler);
                    break;

                case 3:
                    handler.listFiles();
                    System.out.println("Please enter 'q' to quit");
                    String exit = scanner.nextLine();
                    if (exit.equalsIgnoreCase("q")) {
                        return;
                    }
                    break;

                case 4:
                    searchFiles(handler, scanner);
                    break;

                case 5:
                    handler.listFiles();
                    System.out.println("Please enter a file name you wish to preview the first 5 lines of:");
                    String file_name = scanner.nextLine();
                    if(handler.fileExists(file_name, libraryPath)) {
                        previewingScroll(scanner,handler,file_name,libraryPath);
                    } else {
                        System.out.println("File does not exist.");
                    }
                    break;

                case 6:
                    handler.listFiles();
                    System.out.println("Please enter a file name you wish to download: ");
                    String fiLeName = scanner.nextLine();
                    System.out.println("Provide the download path: ");
                    String downloadPath = scanner.nextLine();
                    handler.downloadFile(fiLeName, downloadPath, libraryPath);
                    saveFileDatabase(DATABASE_PATH, handler);
                    break;

                case 7:
                    handler.listFiles();
                    System.out.println("Please enter name of the file you wish to update (with '.bin' extension at the end): ");
                    String fileName = scanner.nextLine();
                    System.out.println("Please enter the new filepath to update the file with: ");
                    String updatedpath = scanner.nextLine();
                    if (updatedpath != null){
                        String[] output = null;
                        output = handler.UpdateFile(fileName.strip(), updatedpath.strip(), LIBRARY_PATH);
                        if (output[0].equals("true")){
                            saveFileDatabase(DATABASE_PATH, handler);
                            System.out.println(output[1]);
                            break;
                        }
                        else{
                            System.out.println(output[1]);
                        }

                    }
                    else{
                        System.out.println("The entered path cannot be null.");
                    }

                    break;

                case 8:
                    return;  // Return to main user/admin menu
                case 9:
                    System.out.println("Exiting program...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option. Please choose again.");
            }
        }
    }

    private static void userMenu(Scanner scanner, DatabaseHandler handler) {
        boolean userRunning = true;
        while (userRunning) {
            printUserTypeDisplay();
            System.out.print("Please choose which option you would like to use:\n");
            System.out.println("1. Update your details");
            System.out.println("2. Continue with program");
            System.out.println("3. Exit");
            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid option number.");
                continue;
            }

            switch (choice) {
                case 1:
                    UserHandler.printCurrUser(user);
                    System.out.println("Please enter the user information you would like to update: " +
                            "(enter back to cancel)");
                    String toUpdate = scanner.nextLine();
                    UserHandler.updateUser(user, toUpdate);
                    break;
                case 2:
                    return;
                case 3:
                    System.exit(0);
                    break;
            }
        }
    }

    private static void adminMenu(Scanner scanner, DatabaseHandler handler) throws InterruptedException {
        boolean adminRunning = true;

        while (adminRunning) {
            printUserTypeDisplay();
            System.out.print("Please choose an option:\n");
            System.out.println("1. List all users");
            System.out.println("2. Add user");
            System.out.println("3. Remove user");
            System.out.println("4. View Stats");
            System.out.println("5. Change Preview Timer");
            System.out.println("6. Continue with program");
            System.out.println("7. Return to Main Menu");
            System.out.println("8. Exit");

            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid option number.");
                continue;
            }

            switch (choice) {
                case 1:
                    List<UserInfo> users = UserInformationInterface.getUserList();
                    AdminHandler.printAllUsers(users);
                    break;

                case 2:
                    AdminHandler.addUser(userInformationInterface);
                    UserDatabase.saveUserDatabase(USERS_DB_PATH);
                    UserDatabase.loadUserDatabase(USERS_DB_PATH);
                    break;

                case 3:
                    AdminHandler.removeUser(userInformationInterface);
                    UserDatabase.saveUserDatabase(USERS_DB_PATH);
                    UserDatabase.loadUserDatabase(USERS_DB_PATH);
                    break;

                case 4:
                    AdminHandler.viewStats(handler, files);
                    break;

                case 5:
                    System.out.println("Enter new timer:");
                    int time = Integer.parseInt(scanner.nextLine());
                    timer = time;
                    break;

                case 6:
                    adminRunning = false;  // Continue to the main loop (program options)
                    break;

                case 7:
                    return;  // Return to main user/admin menu
                case 8:
                    System.out.println("Exiting program...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid option. Please choose again.");
            }
        }
    }

    private static void printUserTypeDisplay() {
        System.out.println("Username: " + loggedInUser+ " UserType: " + user.getUserType());
    }

    private static void login(Scanner scanner) {
        System.out.println("Enter your username and password to log in.");

        while (!isLoggedIn) {
            System.out.print("Username: ");
            String username = scanner.nextLine();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            // Use the userInformationInterface to authenticate the user
            if (userInformationInterface.login(username, password)) {
                isLoggedIn = true;
                loggedInUser = username;
                user = UserInformationInterface.getUserInfo();
                System.out.println("Login successful. Welcome, " + username + "!");
            } else {
                System.out.println("Invalid username or password. Please try again.");
                return;
            }
        }
    }

    public static void register(Scanner scanner) {
        int id = 0;
        System.out.println("Enter your username");
        String username = scanner.nextLine();
        System.out.println("Enter your password");
        String password = scanner.nextLine();
        System.out.println("Enter your email");
        String email = scanner.nextLine();
        System.out.println("Enter your full name");
        String fullName = scanner.nextLine();
        System.out.println("Enter your phone number");
        String phoneNumber = scanner.nextLine();
        System.out.println("Enter desired user ID");
        try {
            id = scanner.nextInt();
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid id number.");
        }
        if (userInformationInterface.register(fullName, id, username, password, email, phoneNumber)) {
            System.out.println("Registration successful. With username: " + username + "!");
            UserDatabase.saveUserDatabase(USERS_DB_PATH);
            UserDatabase.loadUserDatabase(USERS_DB_PATH);
        } else {
            System.out.println("Registration failed. Please try again.");
        }
    }

    public static List<Object> loadFileDatabase(String databasePath) {
        int uploadCount;
        List<Object> list = new ArrayList<>();
        try (FileReader reader = new FileReader(databasePath)) {
            JSONTokener tokener = new JSONTokener(reader);
            JSONObject jsonObject = new JSONObject(tokener);

            files = new ArrayList<>();
            uploadCount = jsonObject.getInt("uploadCount");

            JSONArray filesArray = jsonObject.getJSONArray("files");

            for (int i = 0; i < filesArray.length(); i++) {
                JSONObject fileObject = filesArray.getJSONObject(i);
                int idNo = fileObject.getInt("IdNo");
                String fileName = fileObject.getString("Filename");
                String username = fileObject.getString("Username");
                int userId = fileObject.getInt("UserId");
                String uploadDate = fileObject.getString("UploadDate");
                int downloadCount = fileObject.getInt("DownloadCount");
                files.add(new FileID(idNo, fileName, username, userId, uploadDate, downloadCount));
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("No file database found. Starting with an empty list.");
            files = new ArrayList<>();
            uploadCount = 0;
        }
        list.add(uploadCount);
        list.add(files);
        return list;
    }

    public static void saveFileDatabase(String databasePath,DatabaseHandler handler) {
        try (FileWriter file = new FileWriter(databasePath)) {
            // Create JSON object for file data
            JSONObject jsonObject = new JSONObject();
            JSONArray filesArray = new JSONArray();
            int uploadCount = handler.getUploadCount();
            jsonObject.put("uploadCount", uploadCount);

            for (FileID fileID : files) {
                JSONObject fileObject = new JSONObject();
                fileObject.put("IdNo", fileID.getIdNo());
                fileObject.put("Filename", fileID.getFileName());
                fileObject.put("Username", fileID.getUsername());
                fileObject.put("UserId", fileID.getUserID());
                fileObject.put("UploadDate", fileID.getUploadDate());
                fileObject.put("DownloadCount", fileID.getDownloadCount());
                filesArray.put(fileObject);
            }
            jsonObject.put("files", filesArray);

            // Write the JSON object to the file
            file.write(jsonObject.toString(4));  // 4 spaces for indentation
            System.out.println("File database saved successfully.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void previewingScroll(Scanner scanner, DatabaseHandler handler, String filename, String libraryPath)
            throws InterruptedException {

        System.out.print("\033\143");
        System.out.flush();
        handler.previewFile(filename, libraryPath);
        int initial_timer = timer;

        while (timer > 0) {
            Thread.sleep(1000);
            timer = timer - 1;
        }

        if (timer == 0) {
            System.out.print("\033\143");
            System.out.flush();
            System.out.println("Timer ran out. Exiting...");
            timer = initial_timer;
            return;
        }

        String exit = scanner.nextLine();
        if (exit.equalsIgnoreCase("q")) {
            System.out.print("\033\143");
            System.out.flush();
            System.out.println("Exiting...");
            timer = initial_timer;
            return;
        }
    }

    private static void searchFiles(DatabaseHandler handler, Scanner scanner) {
        while (true) {
            System.out.println("Select a search criteria:");
            System.out.println("1. Uploader ID");
            System.out.println("2. Scroll ID");
            System.out.println("3. File name");
            System.out.println("4. Upload date");
            System.out.println("5. Exit");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid option number.");
                System.out.println("Press Enter to continue.");
                scanner.nextLine();
                continue;
            }

            List<FileID> results = new ArrayList<>();
            boolean validInput = true;

            switch (choice) {
                case 1:
                    System.out.print("Enter uploader ID: ");
                    String userIdStr = scanner.nextLine();
                    if (!userIdStr.trim().isEmpty()) {
                        try {
                            Integer userId = Integer.parseInt(userIdStr);
                            results = handler.searchFiles(userId, null, null, null);
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid integer.");
                            validInput = false;
                        }
                    } else {
                        System.out.println("Uploader ID cannot be empty.");
                        validInput = false;
                    }
                    break;

                case 2:
                    System.out.print("Enter scroll ID: ");
                    String scrollIdStr = scanner.nextLine();
                    if (!scrollIdStr.trim().isEmpty()) {
                        try {
                            Integer scrollId = Integer.parseInt(scrollIdStr);
                            results = handler.searchFiles(null, scrollId, null, null);
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid integer.");
                            validInput = false;
                        }
                    } else {
                        System.out.println("Scroll ID cannot be empty.");
                        validInput = false;
                    }
                    break;

                case 3:
                    System.out.print("Enter file name: ");
                    String fileName = scanner.nextLine();
                    if (!fileName.trim().isEmpty()) {
                        results = handler.searchFiles(null, null, fileName, null);
                    } else {
                        System.out.println("File name cannot be empty.");
                        validInput = false;
                    }
                    break;

                case 4:
                    System.out.print("Enter upload date (dd/mm/yy): ");
                    String uploadDate = scanner.nextLine();
                    if (!uploadDate.trim().isEmpty()) {
                        results = handler.searchFiles(null, null, null, uploadDate);
                    } else {
                        System.out.println("Upload date cannot be empty.");
                        validInput = false;
                    }
                    break;

                case 5:
                    return;

                default:
                    System.out.println("Invalid option. Please choose again.");
                    validInput = false;
            }

            if (!validInput) {
                System.out.println("Press Enter to continue.");
                scanner.nextLine();
                continue;
            }

            if (results.isEmpty()) {
                System.out.println("No files matched the search criteria.");
            } else {
                for (FileID file : results) {
                    System.out.println(file.toString());
                }
            }

            System.out.println("Press Enter to return to the search menu or enter 'q' to quit:");
            String returnOption = scanner.nextLine();
            if (returnOption.equalsIgnoreCase("q")) {
                return;
            }
        }
    }

}