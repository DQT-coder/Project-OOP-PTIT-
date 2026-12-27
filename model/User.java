package model;

public abstract class User {
    private String userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String role;

    public User(String userId, String username, String password, String fullName, String email) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getPassword() {
        return password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public abstract void displayDashboard();

    @Override
    public String toString() {
        return "[" + role + "] " + fullName;
    }
}
