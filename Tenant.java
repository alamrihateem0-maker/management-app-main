package com.management.models;

public class Tenant {
    private int id;
    private String name;
    private String phone;
    private String tenantNumber;
    private int elecPrev;
    private int elecCurr;
    private int waterPrev;
    private int waterCurr;
    private int rentPrice;
    private int cleanPrice;
    private String whatsapp;
    private String startDate;

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getTenantNumber() { return tenantNumber; }
    public void setTenantNumber(String tenantNumber) { this.tenantNumber = tenantNumber; }

    public int getElecPrev() { return elecPrev; }
    public void setElecPrev(int elecPrev) { this.elecPrev = elecPrev; }

    public int getElecCurr() { return elecCurr; }
    public void setElecCurr(int elecCurr) { this.elecCurr = elecCurr; }

    public int getWaterPrev() { return waterPrev; }
    public void setWaterPrev(int waterPrev) { this.waterPrev = waterPrev; }

    public int getWaterCurr() { return waterCurr; }
    public void setWaterCurr(int waterCurr) { this.waterCurr = waterCurr; }

    public int getRentPrice() { return rentPrice; }
    public void setRentPrice(int rentPrice) { this.rentPrice = rentPrice; }

    public int getCleanPrice() { return cleanPrice; }
    public void setCleanPrice(int cleanPrice) { this.cleanPrice = cleanPrice; }

    public String getWhatsapp() { return whatsapp; }
    public void setWhatsapp(String whatsapp) { this.whatsapp = whatsapp; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
}