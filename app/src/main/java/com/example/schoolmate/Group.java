package com.example.schoolmate;

import java.util.ArrayList;
import java.util.List;

public class Group {
    private String id;
    private String name;
    private String description;
    private String ownerId;
    private List<String> memberIds;

    // Default constructor required for Firebase / serialization
    public Group() {
        this.memberIds = new ArrayList<>();
    }

    public Group(String id, String name, String description, String ownerId, List<String> memberIds) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.ownerId = ownerId;
        this.memberIds = memberIds != null ? memberIds : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<String> memberIds) {
        this.memberIds = memberIds;
    }
}
