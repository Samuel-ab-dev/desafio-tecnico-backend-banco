package com.seleste.desafio_tecnico_backend.api.business.events;

import com.seleste.desafio_tecnico_backend.entities.UserEntity;
import com.seleste.desafio_tecnico_backend.service.NotificationService;
import com.seleste.desafio_tecnico_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationListener {
    private final UserService userService;
    private final NotificationService notificationService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTransactionCompleted(TransactionCompletedEvent event) {
        UserEntity sender = userService.getUserEntityByID(event.senderId());
        UserEntity receiver = userService.getUserEntityByID(event.receiverId());

        notificationService.sendNotification(
                sender,
                "Transferência realizada com sucesso"
        );

        notificationService.sendNotification(
                receiver,
                "Você recebeu uma transferência com sucesso"
        );
    }
}
