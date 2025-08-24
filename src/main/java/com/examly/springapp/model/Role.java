package com.examly.springapp.model;

public enum Role {
    ADMIN, HOSPITAL, ORGAN_BANK, DONOR;

    public static Role from(String s) {
        return Role.valueOf(s.trim().toUpperCase());
    }
}
