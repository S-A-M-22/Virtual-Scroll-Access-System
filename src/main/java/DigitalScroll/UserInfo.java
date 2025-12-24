package DigitalScroll;

public class UserInfo {
    String fullName;
    int userID;
    String password;
    String emailAddress;
    String phoneNumber;
    String username;
    UserType userType;

    public UserInfo(String fullName, int userID, String password, String emailAddress, String phoneNumber,
                    String username) {
        this.fullName = fullName;
        this.userID = userID;
        this.password = password;
        this.emailAddress = emailAddress;
        this.phoneNumber = phoneNumber;
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean setFullName(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            throw new IllegalArgumentException("FullName cannot be null or empty");
        } else {
            for (Character c : fullName.toCharArray()) {
                if (!Character.isLetter(c) && !Character.isWhitespace(c)) {
                    throw new IllegalArgumentException("Full name must contain only letters");
                }
            }
            this.fullName = fullName;
            return true;
        }
    }

    public int getUserID() {
        return userID;
    }

    public boolean setUserID(int userID) {
        if (userID < 0) {
            throw new IllegalArgumentException("Invalid userID");
        }
        this.userID = userID;
        return true;
    }

    public String getPassword() {
        return password;
    }

    public boolean setPassword(String password) {
        int numCount = 0;
        int capitalCount = 0;
        if (password == null) {
            throw new IllegalArgumentException("Password can't be null");
        } else if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        } else {
            for (char c : password.toCharArray()) {
                if (Character.isDigit(c)) {
                    numCount++;
                }
                if (Character.isUpperCase(c)) {
                    capitalCount++;
                }
            }
            if (numCount == 0 || capitalCount == 0) {
                throw new IllegalArgumentException("Password needs to contain at least one number and one capital letter");
            } else {
                this.password = password;
                return true;
            }
        }
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public boolean setEmailAddress(String emailAddress) {
        if (emailAddress == null || !emailAddress.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address");
        } else {
            this.emailAddress = emailAddress;
            return true;
        }
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Phone number can't be null");
        } else {
            for (Character c : phoneNumber.toCharArray()) {
                if (!Character.isDigit(c)) {
                    throw new IllegalArgumentException("Phone number must contain only digits");
                }
            }
            if (phoneNumber.length() != 10) {
                throw new IllegalArgumentException("Phone number must be 10 digits long");
            } else {
                this.phoneNumber = phoneNumber;
                return true;
            }
        }
    }

    public String getUsername() {
        return username;
    }

    public boolean setUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username can't be null");
        } else {
            this.username = username;
            return true;
        }
    }

    public UserType getUserType() {
        return userType;
    }

    public boolean setUserType(String userTypeString) {
        if (userTypeString == null) {
            throw new IllegalArgumentException("UserType can't be null");
        }
        switch (userTypeString.toLowerCase()) {
            case "admin":
                this.userType = UserType.ADMIN;
                break;
            case "normal":
                this.userType = UserType.NORMAL;
                break;
            case "guest":
                this.userType = UserType.GUEST;
                break;
            default:
                throw new IllegalArgumentException("Invalid user type");
        }
        return true;
    }
}

