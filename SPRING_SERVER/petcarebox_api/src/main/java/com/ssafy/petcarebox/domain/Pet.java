package com.ssafy.petcarebox.domain;

public class Pet {
    private int id;
    private String ownerId;
    private String name;
    private String type;
    private String breed;
    private int age;
    private double weight;
    private String healthIssue;

    // 기본 생성자 (MyBatis 등에서 사용)
    public Pet() {}

    // [중요] AuthService에서 사용하는 생성자 (순서 중요!)
    public Pet(String ownerId, String name, String type, String breed, int age, double weight, String healthIssue) {
        this.ownerId = ownerId;
        this.name = name;
        this.type = type;
        this.breed = breed;
        this.age = age;
        this.weight = weight;
        this.healthIssue = healthIssue;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public String getHealthIssue() { return healthIssue; }
    public void setHealthIssue(String healthIssue) { this.healthIssue = healthIssue; }
}