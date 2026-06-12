package com.ssafy.petcarebox.domain;

public class Reservation {
    private Long id;
    private String userId;
    private Long storeId;
    private String service;
    private Long reservedAt;
    private String status;
    private String memo;
    private Long createdAt;

    public Reservation() {}

    public Reservation(Long id, String userId, Long storeId, String service,
                       Long reservedAt, String status, String memo, Long createdAt) {
        this.id = id;
        this.userId = userId;
        this.storeId = storeId;
        this.service = service;
        this.reservedAt = reservedAt;
        this.status = status;
        this.memo = memo;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public Long getReservedAt() { return reservedAt; }
    public void setReservedAt(Long reservedAt) { this.reservedAt = reservedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }
}
