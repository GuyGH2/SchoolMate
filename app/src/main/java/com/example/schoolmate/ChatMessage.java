package com.example.schoolmate;

public class ChatMessage {
    private String id;
    private String senderId;
    private String senderEmail;
    private String text;
    private long timestamp;

    // Default constructor required for Firebase / serialization
    public ChatMessage() {
    }

    public ChatMessage(String id, String senderId, String senderEmail, String text, long timestamp) {
        this.id = id;
        this.senderId = senderId;
        this.senderEmail = senderEmail;
        this.text = text;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
