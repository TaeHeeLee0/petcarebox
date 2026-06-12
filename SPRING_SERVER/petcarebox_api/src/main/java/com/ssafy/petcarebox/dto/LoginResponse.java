// [Server] com.ssafy.petcarebox.dto.LoginResponse.java
package com.ssafy.petcarebox.dto;

public class LoginResponse {
    private String id;
    private String name;
    private int stamps;
    
    // [New] 펫 정보 추가
    private String petName;
    private String petType; // dog or cat
    private String petHealthIssue;

    public LoginResponse(String id, String name, int stamps, String petName, String petType, String petHealthIssue) {
        this.id = id;
        this.name = name;
        this.stamps = stamps;
        this.petName = petName;
        this.petType = petType;
        this.petHealthIssue = petHealthIssue;
    }

    // Getters...
    public String getId() { return id; }
    public String getName() { return name; }
    public int getStamps() { return stamps; }
    public String getPetName() { return petName; }
    public String getPetType() { return petType; }
    public String getPetHealthIssue() { return petHealthIssue; }
}