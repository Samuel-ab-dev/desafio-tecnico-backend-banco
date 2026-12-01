package com.seleste.desafio_tecnico_backend.service;

import com.seleste.desafio_tecnico_backend.api.business.request.NotificationInDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final RestClient restClient;

    public void sendNotification(UserEntity user, String message) {
        String email = user.getEmail();
        NotificationInDTO inDTO = new NotificationInDTO(email, message);
        ResponseEntity<String> notificationResponse = restClient.post()
                .uri("/api/authorize")
                .body(inDTO)
                .retrieve()
                .toEntity(String.class);
        if (!(notificationResponse.getStatusCode() == HttpStatus.OK)) {
            System.out.println("Erro ao enviar notificação");
            throw new RuntimeException("Notificação está fora do ar");
        }
    }
}
