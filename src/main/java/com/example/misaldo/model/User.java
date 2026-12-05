package com.example.misaldo.model;

public class User {

    private int id;

    private String username;
    private String password;
    private String email;
    private float defaultPercent;
    private Salary idSalario;

    public User() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public float getDefaultPercent() {
        return defaultPercent;
    }

    public void setDefaultPercent(float defaultPercent) {
        this.defaultPercent = defaultPercent;
    }

    public Salary getIdSalario() {
        return idSalario;
    }

    public void setIdSalario(Salary idSalario) {
        this.idSalario = idSalario;
    }

}
