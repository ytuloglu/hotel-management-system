package com.hotelmanagement.model;

public class Employee extends Person implements ILoginable {
    private String username;
    private String password;
    private String role;
    private transient boolean loggedIn;

    public Employee() {
        // For serializers.
    }

    public Employee(String fullName, String email, String phone, String username, String password, String role) {
        super(fullName, email, phone);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    @Override
    public boolean login(String username, String password) {
        boolean ok = this.username != null
                && this.password != null
                && this.username.equals(username)
                && this.password.equals(password);
        this.loggedIn = ok;
        return ok;
    }

    @Override
    public void logout() {
        this.loggedIn = false;
    }

    @Override
    public boolean isLoggedIn() {
        return loggedIn;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
