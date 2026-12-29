package com.college.blooddonor.kafka;

import com.college.blooddonor.dto.BloodRequestEvent;
import com.college.blooddonor.dto.DonorNotificationEvent;
import com.college.blooddonor.model.BloodRequest;
import com.college.blooddonor.model.Donor;
import com.college.blooddonor.repository.BloodRequestRepository;
import com.college.blooddonor.repository.DonorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

// This class is "always listening" in the background.
// The moment ANY message lands in "blood-request-events", the method below
// automatically runs - nobody calls it directly, Kafka triggers it.
@Component
public class MatchingConsumer {

    public static final String NOTIFICATION_TOPIC = "donor-notification-events";

    @Autowired
    private DonorRepository donorRepository;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private KafkaTemplate<String, DonorNotificationEvent> kafkaTemplate;

    @KafkaListener(topics = BloodRequestProducer.TOPIC, groupId = "matching-group")
    public void handleRequest(BloodRequestEvent event) { //requestId, bloodGroup, city, hospitalName
        System.out.println("[MATCHING] Received request " + event.getRequestId()
                + " -> searching donors...");

        // Step 1: find donors matching blood group + city
        List<Donor> matchedDonors = donorRepository
                .findByBloodGroupAndCityIgnoreCaseAndAvailableTrue(event.getBloodGroup(), event.getCity());

        // Step 2: update the request status so the UI can show progress
        BloodRequest request = bloodRequestRepository.findById(event.getRequestId()).orElse(null);
        if (request != null) {
            request.setStatus("MATCHING");
            bloodRequestRepository.save(request);
        }

        // Step 3: for EACH matched donor, publish a separate notification event
        for (Donor donor : matchedDonors) {
            DonorNotificationEvent notification = new DonorNotificationEvent(
                    event.getRequestId(), donor.getId(), donor.getName(),
                    donor.getPhone(), event.getHospitalName(), event.getBloodGroup()
            );
            kafkaTemplate.send(NOTIFICATION_TOPIC, notification); //donor-notification-events
        }

        System.out.println("[MATCHING] Found " + matchedDonors.size()
                + " matching donor(s) for request " + event.getRequestId());

        if (request != null) {
            // If nobody matched, say so clearly instead of showing a misleading "notified" status
            request.setStatus(matchedDonors.isEmpty() ? "NO_DONORS_FOUND" : "DONORS_NOTIFIED");
            bloodRequestRepository.save(request);
        }
    }
}
