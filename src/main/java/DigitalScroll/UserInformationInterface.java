package DigitalScroll;

import java.util.List;

public class UserInformationInterface {
    private static List<UserInfo> userInfos;
    private static UserInfo currentUser;

    public UserInformationInterface(List<UserInfo> userInfo) {
        this.userInfos = userInfo;
    }


    public boolean register(String fullName, int userID, String username, String password, String emailAddress,
                            String phoneNumber) {
        for (UserInfo user : userInfos) {
            if (user.getUsername().equals(username)) {
                System.out.println("Error: Username already exists.");
                return false;
            }
            if (user.getUserID() == userID) {
                System.out.println("Error: UserID already exists.");
                return false;
            }
        }

        UserInfo newUser = new UserInfo(null, 0, null, null, null,
                null);
        try {
            newUser.setUsername(username);
            newUser.setPassword(password);
            newUser.setEmailAddress(emailAddress);
            newUser.setPhoneNumber(phoneNumber);
            newUser.setFullName(fullName);
            newUser.setUserID(userID);
            newUser.setUserType("normal");
        } catch (Exception e) {
            e.printStackTrace();
        }
        userInfos.add(newUser);
        return true;
    }

    public boolean login(String username, String password) {
        for (UserInfo user : userInfos) {
            if (user.getUsername().equals(username)) {
                if (password.equals(user.getPassword())) {
                    System.out.println("Login successful.");
                    currentUser = user;
                    return true;
                } else {
                    System.out.println("Error: Incorrect password.");
                    return false;
                }
            }
        }
        System.out.println("Error: Username not found.");
        return false;
    }

    public static UserInfo getUserInfo() {
        return currentUser;
    }

    public static UserInfo findUser(int userID) {
        for (UserInfo user : userInfos) {
            if (user.getUserID() == userID) {
                return user;
            }
        }
        return null;
    }

    public static List<UserInfo> getUserList() {
        return userInfos;
    }

    public boolean adminAddUser(String fullName, int userID, String username, String password, String emailAddress,
                                String phoneNumber, String userType) {
        // method register only works for creating 'normal' users.
        for (UserInfo user : userInfos) {
            if (user.getUsername().equals(username)) {
                System.out.println("Error: Username already exists.");
                return false;
            }
            if (user.getUserID() == userID) {
                System.out.println("Error: UserID already exists.");
                return false;
            }
        }

        UserInfo newUser = new UserInfo(null, 0, null, null, null,
                null);
        try {
            if (!newUser.setUsername(username)) {
                return false;
            }
            if (!newUser.setPassword(password)) {
                return false;
            }
            if (!newUser.setEmailAddress(emailAddress)) {
                return false;
            }
            if (!newUser.setPhoneNumber(phoneNumber)) {
                return false;
            }
            if (!newUser.setUserType(userType)) {
                return false;
            }
            if (!newUser.setFullName(fullName)) {
                return false;
            }
            if (!newUser.setUserID(userID)) {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        userInfos.add(newUser);
        return true;
    }

    public boolean removeUserByID(int userID) {
        for (UserInfo user : userInfos) {
            if (user.getUserID() == userID) {
                userInfos.remove(user);
                return true; // User removed successfully
            }
        }
        return false; // User not found
    }
}
