package com.example.qlysuckhoe;

public class MessageModel {

    private String senderId;
    private String senderName;
    private String senderImage;
    private String message;   // text chat
    private String fileBase64; // file ảnh hoặc PDF dạng Base64
    private String fileType;   // "image" hoặc "pdf"
    private String role;
    private String messageId;
    private long timestamp;

    public MessageModel() {} // constructor rỗng Firebase

    public MessageModel(String senderId, String senderName, String senderImage,
                        String message, long timestamp, String role) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderImage = senderImage;
        this.message = message;
        this.role = role;
        this.timestamp = timestamp;
    }

    // Getter & Setter
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderImage() { return senderImage; }
    public void setSenderImage(String senderImage) { this.senderImage = senderImage; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getFileBase64() { return fileBase64; }
    public void setFileBase64(String fileBase64) { this.fileBase64 = fileBase64; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    private String fileName; // tên file PDF

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
}
