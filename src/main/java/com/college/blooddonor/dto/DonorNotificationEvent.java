package com.college.blooddonor.dto;

import java.io.Serializable;

// This "envelope" is created ONCE PER MATCHED DONOR.
// If 5 donors match a request, 5 of these events get sent.
public class DonorNotificationEvent implements Serializable {

    private Long requestId;
    private Long donorId;
    private String donorName;
    private String donorPhone;
    private String hospitalName;
    private String bloodGroup;

    public DonorNotificationEvent() {}

    public DonorNotificationEvent(Long requestId, Long donorId, String donorName,
                                   String donorPhone, String hospitalName, String bloodGroup) {
        this.requestId = requestId;
        this.donorId = donorId;
        this.donorName = donorName;
        this.donorPhone = donorPhone;
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
    }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getDonorPhone() { return donorPhone; }
    public void setDonorPhone(String donorPhone) { this.donorPhone = donorPhone; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
}
