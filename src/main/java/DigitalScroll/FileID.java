package DigitalScroll;



public class FileID {
    int IdNo = 0;
    String FileName = "";
    String UserName = "";
    int UserID = 0;
    String UploadDate = "";
    int DownloadCount = 0;

    public FileID(int IdNo, String FileName, String UserName, int UserID, String UploadDate, int DownloadCount) {
        this.IdNo = IdNo;
        this.FileName = FileName;
        this.UserName = UserName;
        this.UserID = UserID;
        this.UploadDate = UploadDate;
        this.DownloadCount = DownloadCount;
    }

    public int getIdNo() {
        return IdNo;
    }

    public void setIdNo(int IdNo) {
        if (IdNo >= 0 && IdNo < 1000000) {
            this.IdNo = IdNo;
        } else {
            this.IdNo = 0;
            throw new IllegalArgumentException("IdNo must be between 0 and 1000000");
        }
    }

    public String getFileName() {
        return FileName;
    }

    public void setFileName(String FileName) {
        if (FileName != null && !FileName.isEmpty()) {
            this.FileName = FileName;
        } else {
            throw new IllegalArgumentException("FileName cannot be empty");
        }
    }

    public String getUsername() {
        return UserName;
    }

    public void setUsername(String UserName) {
        if (UserName != null) {
            this.UserName = UserName;
        } else {
            this.UserName = "";
            throw new IllegalArgumentException("UserName cannot be empty");
        }
    }

    public int getUserID() {
        return UserID;
    }

    public void setUserID(int UserID) {
        if (UserID >= 0 && UserID < 1000000) {
            this.UserID = UserID;
        } else {
            throw new IllegalArgumentException("UserID must be between 0 and 1000000");
        }
    }

    public String getUploadDate() {
        return UploadDate;
    }

    public void setUploadDate(String UploadDate) {
        if (UploadDate != null && !UploadDate.isEmpty()) {
            this.UploadDate = UploadDate;
        } else {
            throw new IllegalArgumentException("UploadDate cannot be empty");
        }
    }

    public int getDownloadCount() {
        return DownloadCount;
    }

    public void setDownloadCount(int DownloadCount) {
        if (DownloadCount >= 0) {
            this.DownloadCount = DownloadCount;
        } else {
            throw new IllegalArgumentException("DownloadCount cant be negative");
        }
    }

    public String toString() {
        return "File id Number=" + IdNo + ", File Name=" + FileName + ", belong to user=" + UserName;
    }
}
