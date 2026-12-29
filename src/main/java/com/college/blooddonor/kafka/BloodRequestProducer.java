package com.college.blooddonor.kafka;

import com.college.blooddonor.dto.BloodRequestEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

// This class's only job: drop a message into the "blood-request-events" mailbox (topic).
// It does NOT know or care who reads it later - that's the whole point of Kafka.
@Component
public class BloodRequestProducer {

    public static final String TOPIC = "blood-request-events";

    @Autowired
    private KafkaTemplate<String, BloodRequestEvent> kafkaTemplate;

    public void sendRequestEvent(BloodRequestEvent event) {
        kafkaTemplate.send(TOPIC, event);
        System.out.println("[PRODUCER] Sent blood request event: " + event.getRequestId()
                + " for " + event.getBloodGroup() + " in " + event.getCity());
    }
}
