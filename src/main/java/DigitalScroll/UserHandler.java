package DigitalScroll;

import java.util.List;
import java.util.Scanner;

public class UserHandler {

    public static void printCurrUser(UserInfo user) {
        if (user == null) {
            System.out.println("No user exist."); // just in case, basically useless though
        }
        if (user != null) {
            System.out.println("User Information (ID: " + user.getUserID() + "):");
            System.out.println("---------------------");
            System.out.println("Full Name    : " + user.getFullName());
            System.out.println("Email Address: " + user.getEmailAddress());
            System.out.println("Phone Number : " + user.getPhoneNumber());
            System.out.println("Username     : " + user.getUsername());
            System.out.println("Password    : " + user.getPassword());
            System.out.println("---------------------\n");
        } else {
            System.out.println("Incomplete or Null User Detected.");
        }
    }

    public static void updateUser(UserInfo user, String toUpdate) {
        Scanner sc = new Scanner(System.in);
        if (user == null) {
            System.out.println("No user exist.");
        }
        try {
            switch (toUpdate) {
                case "Full Name":
                    System.out.println("What's the new Full Name?.");
                    String fullName = sc.nextLine();
                    user.setFullName(fullName);
                    break;
                case "Email Address":
                    System.out.println("What's the new Email Address?.");
                    String emailAddress = sc.nextLine();
                    user.setEmailAddress(emailAddress);
                    break;
                case "Phone Number":
                    System.out.println("What's the new Phone Number?.");
                    String phoneNumber = sc.nextLine();
                    user.setPhoneNumber(phoneNumber);
                    break;
                case "Username":
                    System.out.println("What's the new Username?.");
                    String username = sc.nextLine();
                    user.setUsername(username);
                    break;
                case "Password":
                    System.out.println("What's the new Password?.");
                    String password = sc.nextLine();
                    user.setUserType(password);
                    break;
                case "back":
                    return;
                default:
                    System.out.println("Invalid user field.");
                    break;
            }
        } catch (Exception e) {
            System.out.println("Invalid user field.");
            e.printStackTrace();
        }
    }
}
