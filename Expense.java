package com.management.models;

import java.util.Calendar;

public class Expense {
    private int id;
    private int value;
    private String description;
    private int year;
    private int month;
    private String notes;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isCurrentMonth() {
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH) + 1;
        return (this.year == currentYear && this.month == currentMonth);
    }
}