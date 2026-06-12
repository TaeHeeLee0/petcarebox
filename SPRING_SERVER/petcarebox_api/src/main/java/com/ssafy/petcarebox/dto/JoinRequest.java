package com.ssafy.petcarebox.dto;

public class JoinRequest {
    private String id;
    private String pass;
    private String name;
    
    // 반려동물 정보
    private String petName;
    private String petType;
    private String petBreed;
    private int petAge;
    private double petWeight;
    private String petHealthIssue;

    // 기본 생성자
    public JoinRequest() {}

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getPetType() { return petType; }
    public void setPetType(String petType) { this.petType = petType; }
    public String getPetBreed() { return petBreed; }
    public void setPetBreed(String petBreed) { this.petBreed = petBreed; }
    public int getPetAge() { return petAge; }
    public void setPetAge(int petAge) { this.petAge = petAge; }
    public double getPetWeight() { return petWeight; }
    public void setPetWeight(double petWeight) { this.petWeight = petWeight; }
    public String getPetHealthIssue() { return petHealthIssue; }
    public void setPetHealthIssue(String petHealthIssue) { this.petHealthIssue = petHealthIssue; }
}