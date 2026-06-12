package com.ssafy.petcarebox.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank
    private String id;
    @NotBlank
    private String pass;

    public LoginRequest() {}

    public String getId() { return id; }
    public String getPass() { return pass; }

    public void setId(String id) { this.id = id; }
    public void setPass(String pass) { this.pass = pass; }
}
