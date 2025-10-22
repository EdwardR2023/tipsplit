package com.example.tips.tipsplit.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Allocation {
    public long tipEventId;
    public Long employeeId; // null means unallocated
    public LocalDate dayKey;
    public LocalDateTime at;
    public int cents;

    public Allocation(long tipEventId, Long employeeId, LocalDate dayKey, LocalDateTime at, int cents) {
        this.tipEventId = tipEventId;
        this.employeeId = employeeId;
        this.dayKey = dayKey;
        this.at = at;
        this.cents = cents;
    }
}
