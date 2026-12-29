package com.college.blooddonor.model;

import jakarta.persistence.*;

// @Entity tells Spring: "this class = a database table"
// Every object we create from this class = one row in that table
@Entity
@Table(name = "donors")
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-increment id (1, 2, 3...)
    private Long id;

    private String name;
    private String phone;
    private String bloodGroup;   // e.g. "O+", "A-", "B+"
    private String city;

    private boolean available = true; // donor can mark themselves unavailable

    // ---- Plain getters and setters (Spring needs these to read/write the fields) ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
