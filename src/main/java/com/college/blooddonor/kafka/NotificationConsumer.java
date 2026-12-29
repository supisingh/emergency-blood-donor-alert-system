package com.college.blooddonor.kafka;

import com.college.blooddonor.dto.DonorNotificationEvent;
import com.college.blooddonor.model.NotificationLog;
import com.college.blooddonor.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// This is the final stage: "actually" notifying the donor.
// In a real product this would call an SMS/WhatsApp API.
// For our academic project, we simulate it with a console log + a database
// record, which is enough to prove the pipeline works end to end.
@Component
public class NotificationConsumer {

    @Autowired
    private NotificationLogRepository notificationLogRepository;

    @KafkaListener(topics = MatchingConsumer.NOTIFICATION_TOPIC, groupId = "notification-group")
    public void notifyDonor(DonorNotificationEvent event) {
        System.out.println("[NOTIFY] >>> Alerting " + event.getDonorName()
                + " (" + event.getDonorPhone() + ") - "
                + event.getHospitalName() + " needs " + event.getBloodGroup());

        NotificationLog log = new NotificationLog();
        log.setRequestId(event.getRequestId());
        log.setDonorName(event.getDonorName());
        log.setDonorPhone(event.getDonorPhone());
        notificationLogRepository.save(log);
    }
}
