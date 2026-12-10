package com.management.models;

public class MeterImage {
    private int id;
    private int tenantId;
    private String imagePath; // المسار الكامل للصورة
    private String type;      // "elec", "water", "general"
    private String date;      // تاريخ الالتقاط
    private String notes;     // ملاحظات

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}