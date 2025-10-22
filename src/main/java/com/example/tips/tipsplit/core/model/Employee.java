package com.example.tips.tipsplit.core.model;

import java.util.concurrent.atomic.AtomicLong;

public class Employee {
    private static final AtomicLong SEQ = new AtomicLong(1);

    public final long id = SEQ.getAndIncrement();
    public String firstName;
    public String lastName;
    public Role role = Role.EMPLOYEE;

    public Employee(String first, String last) {
        this.firstName = first;
        this.lastName = last;
    }

    public String fullName() {
        return (firstName + " " + (lastName == null ? "" : lastName)).trim();
    }
}
