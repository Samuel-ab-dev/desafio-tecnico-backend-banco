package com.seleste.desafio_tecnico_backend.api.service;

import com.seleste.desafio_tecnico_backend.api.business.request.NotificationInDTO;
import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.infrastructure.enums.UserTypes;
import com.seleste.desafio_tecnico_backend.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTests {
    @InjectMocks
    private NotificationService service;

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    UserEntity userEntity;

    @BeforeEach
    void setup() {
        userEntity = UserEntity.builder()
                .id(1L)
                .firstName("Lucia")
                .lastName("Menezes")
                .email("sender@test.com")
                .documentation("999888333999")
                .password("passwordtest")
                .balance(new BigDecimal("100.00"))
                .userTypes(UserTypes.COMMON)
                .build();
    }


    @Test
    void mustSendNotification() {
        String message = "Transação concluída";

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/api/v1/notify"))
                .thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);

        doReturn(requestBodySpec)
                .when(requestBodySpec)
                .body(any(NotificationInDTO.class));

        service.sendNotification(userEntity, message);

        verify(restClient).post();
        verify(requestBodyUriSpec).uri("/api/v1/notify");
        verify(requestBodySpec).body(any(NotificationInDTO.class));
        verify(requestBodySpec).retrieve();
        verify(responseSpec).toBodilessEntity();
    }
}
