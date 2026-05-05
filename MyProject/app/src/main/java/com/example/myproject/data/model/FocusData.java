package com.example.myproject.data.model;

public class FocusData {
    String day;
    float hours;

    public FocusData(String day, float hours) {
        this.day = day;
        this.hours = hours;
    }

    public float getHours() {
        return hours;
    }

    public void setHours(float hours) {
        this.hours = hours;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }
}
