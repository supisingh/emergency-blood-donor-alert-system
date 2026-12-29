package com.college.blooddonor.controller;

import com.college.blooddonor.dto.BloodRequestEvent;
import com.college.blooddonor.kafka.BloodRequestProducer;
import com.college.blooddonor.model.BloodRequest;
import com.college.blooddonor.model.NotificationLog;
import com.college.blooddonor.repository.BloodRequestRepository;
import com.college.blooddonor.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class RequestController {

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private NotificationLogRepository notificationLogRepository;

    @Autowired
    private BloodRequestProducer producer;

    // Called when the hospital submits the "Raise Request" form
    @PostMapping("/requests")
    public String raiseRequest(@RequestParam String hospitalName,
                                @RequestParam String bloodGroup,
                                @RequestParam String city) {

        // 1. Save the request in the database first, status = PENDING
        BloodRequest request = new BloodRequest();
        request.setHospitalName(hospitalName.trim());
        request.setBloodGroup(bloodGroup);
        request.setCity(city.trim());
        request = bloodRequestRepository.save(request);

        // 2. Publish the event to Kafka - this is the ONLY line that starts
        //    the whole background pipeline (matching + notifying)
        BloodRequestEvent event = new BloodRequestEvent(
                request.getId(), bloodGroup, request.getCity(), hospitalName.trim()
        );
        producer.sendRequestEvent(event);

        // 3. Send the hospital to a status page where they can watch it update live
        return "redirect:/requests/" + request.getId();
    }

    // The status PAGE (HTML)
    @GetMapping("/requests/{id}")
    public String viewStatusPage(@PathVariable Long id) {
        return "request-status"; // the actual data is fetched via JS calling the API below
    }

    // The status DATA (JSON) - the status page's JavaScript calls this every 2 seconds
    @GetMapping("/api/requests/{id}/status")
    @ResponseBody
    public Map<String, Object> getStatus(@PathVariable Long id) {
        BloodRequest request = bloodRequestRepository.findById(id).orElseThrow();
        List<NotificationLog> notified = notificationLogRepository.findByRequestId(id);

        Map<String, Object> result = new HashMap<>();
        result.put("id", request.getId());
        result.put("hospitalName", request.getHospitalName());
        result.put("bloodGroup", request.getBloodGroup());
        result.put("city", request.getCity());
        result.put("status", request.getStatus());
        result.put("notifiedDonors", notified);
        return result;
    }
}
