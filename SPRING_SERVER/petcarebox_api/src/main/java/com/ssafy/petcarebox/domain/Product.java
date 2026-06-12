package com.ssafy.petcarebox.domain;

public class Product {
    private long id;
    private String name;
    private String type;
    private int price;
    private String img;

    public Product() {}

    public Product(long id, String name, String type, int price, String img) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.price = price;
        this.img = img;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getPrice() { return price; }
    public String getImg() { return img; }

    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setType(String type) { this.type = type; }
    public void setPrice(int price) { this.price = price; }
    public void setImg(String img) { this.img = img; }
}
