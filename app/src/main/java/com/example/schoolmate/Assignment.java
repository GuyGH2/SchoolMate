package com.example.schoolmate;

public class Assignment {
    private String id;
    private String title;
    private String submissionDate;
    private String type; // "Homework", "Exam", or "Project"
    private String subject;
    private String details; // e.g., Page/Exercises for Homework, Notes for Project
    private String time; // e.g., 09:30 AM for Exam
    private String room; // e.g., Room 204 for Exam
    private String groupMembers; // e.g., Alice, Bob for Project
    private boolean isCompleted;

    // Default constructor required for Firebase / serialization
    public Assignment() {
    }

    public Assignment(String id, String title, String submissionDate, String type, String subject, String details, String time, String room, String groupMembers) {
        this.id = id;
        this.title = title;
        this.submissionDate = submissionDate;
        this.type = type;
        this.subject = subject;
        this.details = details;
        this.time = time;
        this.room = room;
        this.groupMembers = groupMembers;
        this.isCompleted = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubmissionDate() {
        return submissionDate;
    }

    public void setSubmissionDate(String submissionDate) {
        this.submissionDate = submissionDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getGroupMembers() {
        return groupMembers;
    }

    public void setGroupMembers(String groupMembers) {
        this.groupMembers = groupMembers;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
