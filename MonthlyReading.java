package com.management.models;

public class MonthlyReading {
    private int id;
    private int tenantId;
    private int year;
    private int month;
    private int elecPrev;
    private int elecCurr;
    private int waterPrev;
    private int waterCurr;
    private boolean paid; // قد نستغني عنه مستقبلاً
    private String notes;
    private int otherAmount;
    private int paidAmount;

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getElecPrev() { return elecPrev; }
    public void setElecPrev(int elecPrev) { this.elecPrev = elecPrev; }

    public int getElecCurr() { return elecCurr; }
    public void setElecCurr(int elecCurr) { this.elecCurr = elecCurr; }

    public int getWaterPrev() { return waterPrev; }
    public void setWaterPrev(int waterPrev) { this.waterPrev = waterPrev; }

    public int getWaterCurr() { return waterCurr; }
    public void setWaterCurr(int waterCurr) { this.waterCurr = waterCurr; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getOtherAmount() { return otherAmount; }
    public void setOtherAmount(int otherAmount) { this.otherAmount = otherAmount; }

    public int getPaidAmount() { return paidAmount; }
    public void setPaidAmount(int paidAmount) { this.paidAmount = paidAmount; }

    // Consumption helpers
    public int getElecConsumption() { return elecCurr - elecPrev; }
    public int getWaterConsumption() { return waterCurr - waterPrev; }
}