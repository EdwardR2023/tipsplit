package com.example.tips.tipsplit.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ShiftEvent {
    public long employeeId;
    public LocalDate dayKey;
    public LocalDateTime at;
    public ShiftEventType type;

    public ShiftEvent(long empId, LocalDate dayKey, LocalDateTime at, ShiftEventType type) {
        this.employeeId = empId;
        this.dayKey = dayKey;
        this.at = at;
        this.type = type;
    }
}
