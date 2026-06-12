package com.ssafy.petcarebox.domain;

public class Store {
    private long id;
    private String name;
    private String type;      // HOSPITAL, SHOP, ETC
    private String phone;
    private String address;
    private double lat;       // 위도
    private double lng;       // 경도
    private String openTime;
    private String closeTime;

    // Getters & Setters (Lombok @Data를 쓰신다면 생략 가능)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }
    public String getCloseTime() { return closeTime; }
    public void setCloseTime(String closeTime) { this.closeTime = closeTime; }
}