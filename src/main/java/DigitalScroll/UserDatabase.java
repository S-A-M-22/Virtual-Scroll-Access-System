package DigitalScroll;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.*;
import java.util.Base64.Encoder;
import java.util.Base64.Decoder;

public class UserDatabase {
   private static List<UserInfo> userInfo;

    public List<UserInfo> getUserInfo() {
        return userInfo;
    }

    public static void loadUserDatabase(String databaseName) {
        try (FileReader reader = new FileReader(databaseName)) {
            JSONTokener tokener = new JSONTokener(reader);
            JSONObject jsonObject = new JSONObject(tokener);

            userInfo = new ArrayList<>();
            Set<String> usernames = new HashSet<>();
            Set<Integer> ids = new HashSet<>();
            JSONArray filesArray = jsonObject.getJSONArray("users");
            for (int i = 0; i < filesArray.length(); i++) {
                JSONObject fileObject = filesArray.getJSONObject(i);
                String fullName = fileObject.getString("fullName");
                int userID = fileObject.getInt("userID");
                String encodedPassword = fileObject.getString("password");
                Base64.Decoder dec = Base64.getDecoder();
                String decodedPassword = new String(dec.decode(encodedPassword));
                String emailAddress  = fileObject.getString("emailAddress");
                String phoneNumber = fileObject.getString("phoneNumber");
                String username = fileObject.getString("username");
                String userType = fileObject.getString("type");

                UserInfo user = new UserInfo(fullName, userID, decodedPassword, emailAddress, phoneNumber, username);

                user.setUserType(userType);

                if (usernames.contains(username)) {
                    System.out.println("Error: Username " + username + " is already taken.");
                    continue;
                }
                if (ids.contains(userID)) {
                    System.out.println("Error: UserID " + userID + " is already taken.");
                    continue;
                }

                usernames.add(username);
                ids.add(userID);

                userInfo.add(user);
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("No file database found. Starting with an empty list.");
            userInfo = new ArrayList<>();
        }
    }

    public static void saveUserDatabase(String databaseName) {
        try (FileWriter file = new FileWriter(databaseName)) {
            JSONObject jsonObject = new JSONObject();
            JSONArray usersArray = new JSONArray();

            Set<String> usernames = new HashSet<>();
            Set<Integer> userIds = new HashSet<>();

            for (UserInfo user : userInfo) {
                String username = user.getUsername();
                int userID = user.getUserID();

                if (usernames.contains(username)) {
                    System.out.println("Skipping duplicate username: " + username);
                    continue;
                }
                if (userIds.contains(userID)) {
                    System.out.println("Skipping duplicate userID: " + userID);
                    continue;
                }

                usernames.add(username);
                userIds.add(userID);

                JSONObject userObject = new JSONObject();
                userObject.put("fullName", user.getFullName());
                userObject.put("userID", user.getUserID());
                Base64.Encoder enc = Base64.getEncoder();
                String passwordEncoded = enc.encodeToString(user.getPassword().getBytes());
                userObject.put("password", passwordEncoded);
                userObject.put("emailAddress", user.getEmailAddress());
                userObject.put("phoneNumber", user.getPhoneNumber());
                userObject.put("username", user.getUsername());
                userObject.put("type", user.getUserType().toString());

                usersArray.put(userObject);
            }

            jsonObject.put("users", usersArray);

            file.write(jsonObject.toString(4));
            System.out.println("File database saved successfully.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<UserInfo> getUserInfoList() {
        return userInfo;
    }
}
