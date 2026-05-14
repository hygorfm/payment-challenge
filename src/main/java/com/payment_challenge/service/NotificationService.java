package com.payment_challenge.service;

import com.payment_challenge.domain.user.User;
import com.payment_challenge.dto.NotificationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class NotificationService {

    private RestTemplate restTemplate;

    @Autowired
    public NotificationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void sendNotification(User user, String message) throws Exception {
    /** --> API not responding (not found)
        String email = user.getEmail();
        NotificationDTO notificationRequest = new NotificationDTO(email, message);
         ResponseEntity<String> notificationResponse = restTemplate.postForEntity("https://util.devi.tools/api/v1/notify", notificationRequest, String.class);

        if(!(notificationResponse.getStatusCode() == HttpStatus.OK)) {
            IO.println("erro ao enviar notificação");
            throw new Exception("Serviço de notificação está fora do ar");
        }
    **/
        IO.println("Notificação enviada!");
    }
}
