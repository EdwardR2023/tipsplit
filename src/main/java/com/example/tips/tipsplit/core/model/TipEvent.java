package com.example.tips.tipsplit.core.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TipEvent {
    public long id;
    public LocalDate dayKey;
    public LocalDateTime at;
    public int cents;
    public String source;

    public TipEvent(long id, LocalDate dayKey, LocalDateTime at, int cents, String source) {
        this.id = id;
        this.dayKey = dayKey;
        this.at = at;
        this.cents = cents;
        this.source = source;
    }
}
