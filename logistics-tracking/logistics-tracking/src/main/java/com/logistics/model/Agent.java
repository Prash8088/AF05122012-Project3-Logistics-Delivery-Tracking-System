package com.logistics.model;

public class Agent {
    private int id;
    private String name;
    private String contact;
    private String email;
    private String passwordHash;

    public Agent() { }

    public Agent(int id, String name, String contact, String email, String passwordHash) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    @Override
    public String toString() {
        return id + " | " + name + " | " + contact;
    }
}
