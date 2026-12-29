package com.college.blooddonor.dto;

import java.io.Serializable;

// This is the "envelope" that goes into the Kafka mailbox the moment
// a hospital raises a request. Any service listening on this topic
// gets a copy of this exact object.
public class BloodRequestEvent implements Serializable {

    private Long requestId;
    private String bloodGroup;
    private String city;
    private String hospitalName;

    public BloodRequestEvent() {} // Kafka needs an empty constructor to rebuild the object

    public BloodRequestEvent(Long requestId, String bloodGroup, String city, String hospitalName) {
        this.requestId = requestId;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.hospitalName = hospitalName;
    }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
}
