package com.example.myproject.data.model;

public class ToDo {
    private int id;
    private String category;
    private String title;
    private String descrips;
    private String dateTime;
    private String date;
    private int priority;
    private boolean isDone;

    public ToDo() {}

    public ToDo(String category, String title, String descrips, String dateTime, String date, int priority, boolean isDone) {
        this.category = category;
        this.title = title;
        this.descrips = descrips;
        this.dateTime = dateTime;
        this.date = date;
        this.priority = priority;
        this.isDone = isDone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescrips() { return descrips; }
    public void setDescrips(String descrips) { this.descrips = descrips; }
    public String getTime() { return dateTime; }
    public void setTime(String time) { this.dateTime = time; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public boolean isDone() { return isDone; }
    public void setDone(boolean done) { isDone = done; }
}
