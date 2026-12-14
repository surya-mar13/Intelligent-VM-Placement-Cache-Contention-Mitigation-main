package com.intelligentvmplacement.models;

public class UserAccount {

    private final int id;
    private final String username;
    private final String password;
    private final String role;
    private final String fullName;

    public UserAccount(int id, String username, String password, String role, String fullName) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }
}
