package com.example.myproject.data.model;

import java.time.LocalDate;

public class NameNumOfDay {
    private LocalDate date;
    private boolean isSelected;
    private boolean hasEvent;

    public NameNumOfDay(LocalDate date, boolean isSelected, boolean hasEvent) {
        this.date = date;
        this.isSelected = isSelected;
        this.hasEvent = hasEvent;
    }

    public NameNumOfDay(LocalDate date){
        this.date = date;
        isSelected = false;
        hasEvent = true;
    }

    public LocalDate getDate() { return date; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
    public boolean isHasEvent() { return hasEvent; }
    public void setHasEvent(boolean hasEvent) { this.hasEvent = hasEvent; }
}
