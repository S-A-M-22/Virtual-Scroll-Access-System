package DigitalScroll;

import java.io.File;
import java.util.List;
import java.util.Scanner;


public class AdminHandler {

    public static void printAllUsers(List<UserInfo> users) {
        if (users == null || users.isEmpty()) {
            System.out.println("No users exist."); // just in case, basically useless though
        }
        for (UserInfo user : users) {
            if (user != null) {
                System.out.println("User Information (ID: " + user.getUserID() + "):");
                System.out.println("---------------------");
                System.out.println("Full Name    : " + user.getFullName());
                System.out.println("Email Address: " + user.getEmailAddress());
                System.out.println("Phone Number : " + user.getPhoneNumber());
                System.out.println("Username     : " + user.getUsername());
                System.out.println("User Type    : " + user.getUserType());
                System.out.println("---------------------\n");
            } else {
                System.out.println("Incomplete or Null User Detected.");
            }
        }
    }

    public static boolean addUser(UserInformationInterface UII) {
        Scanner scanner = new Scanner(System.in);
        int userID = 0;

        System.out.println("Enter User ID: ");
        String userIDString = scanner.nextLine();
        try {
            userID = Integer.parseInt(userIDString);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID, must be integer.");
            return false;
        }

        System.out.println("Enter Full Name: ");
        String fullName = scanner.nextLine();

        System.out.println("Enter Email Address: ");
        String emailAddress = scanner.nextLine();

        System.out.println("Enter Phone Number: ");
        String phoneNumber = scanner.nextLine();

        System.out.println("Enter Username: ");
        String username = scanner.nextLine();

        System.out.println("Enter Password: ");
        String password = scanner.nextLine();

        System.out.println("Enter User Type: ");
        String userType = scanner.nextLine();

        if (UII.adminAddUser(fullName, userID, username, password, emailAddress, phoneNumber, userType)) {
            System.out.println("User added successfully.");
            return true;
        } else {
            System.out.println("No users added. Please try again.");
            return false;
        }
    }

    public static boolean removeUser(UserInformationInterface UII) {
        Scanner scanner = new Scanner(System.in);
        int userID;

        System.out.println("Enter User ID to remove: ");
        String userIDString = scanner.nextLine();
        try {
            userID = Integer.parseInt(userIDString);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID, must be integer.");
            return false;
        }
        if (UII.removeUserByID(userID)) {
            System.out.println("User removed successfully.");
            return true;
        } else {
            System.out.println("No users removed. Please try again.");
            return false;
        }
    }

    public static void viewStats(DatabaseHandler handler, List<FileID> files) {
        System.out.println("Summary Stats:");
        System.out.println("---------------------");
        System.out.println("Total Scrolls Uploaded: " + handler.getUploadCount());
        for (FileID file : files) {
            String filename = file.getFileName();
            int downloadCount = file.getDownloadCount();
            int fileID = file.getIdNo();
            System.out.println("File: " + filename + ", FileID: " + fileID + " has download count of " +
                    downloadCount + "." );
        }
        System.out.println("---------------------\n");

    }
}
