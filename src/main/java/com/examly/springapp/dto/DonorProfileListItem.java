package com.examly.springapp.dto;

import com.examly.springapp.model.DonorProfile;

public class DonorProfileListItem {
    private Long id;
    private String name;
    private String phoneMasked;
    private String emailMasked;
    private String bloodGroup;
    private String city;
    private String state;

    public static DonorProfileListItem from(DonorProfile d) {
        DonorProfileListItem r = new DonorProfileListItem();
        r.id = d.getId();
        r.name = d.getName();
        r.bloodGroup = d.getBloodGroup();
        r.city = d.getCity();
        r.state = d.getState();
        r.phoneMasked = maskPhone(d.getPhone());
        r.emailMasked = maskEmail(d.getEmail());
        return r;
    }

    private static String maskPhone(String p) {
        if (p == null || p.length() < 4) return p;
        return "****" + p.substring(p.length() - 4);
    }
    private static String maskEmail(String e) {
        if (e == null || !e.contains("@")) return e;
        String[] parts = e.split("@", 2);
        String local = parts[0];
        String domain = parts[1];
        String show = local.length() <= 2 ? local.substring(0,1) : local.substring(0,2);
        return show + "*****@" + domain;
    }

    // getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhoneMasked() { return phoneMasked; }
    public String getEmailMasked() { return emailMasked; }
    public String getBloodGroup() { return bloodGroup; }
    public String getCity() { return city; }
    public String getState() { return state; }
}
