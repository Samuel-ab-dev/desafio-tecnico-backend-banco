package com.seleste.desafio_tecnico_backend.service;

import com.seleste.desafio_tecnico_backend.api.business.request.NotificationInDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class NotificationService {
    private static final Logger log =
            LoggerFactory.getLogger(NotificationService.class);
    private final RestClient restClient;

    public NotificationService(
            @Qualifier("notificationRestClient")
            RestClient restClient) {

        this.restClient = restClient;
    }

    public void sendNotification(UserEntity user, String message) {
        String email = user.getEmail();
        NotificationInDTO inDTO = new NotificationInDTO(email, message);
        try {
            restClient.post()
                    .uri("/api/v1/notify")
                    .body(inDTO)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Falhao ao enviar notificação",
                    e);
        }
    }
}
