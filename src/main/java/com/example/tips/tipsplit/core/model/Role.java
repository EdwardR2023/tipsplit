package com.example.tips.tipsplit.core.model;

public enum Role {
    EMPLOYEE(1),
    MANAGER(0);

    public final int weight;
    Role(int weight) { this.weight = weight; }
}
