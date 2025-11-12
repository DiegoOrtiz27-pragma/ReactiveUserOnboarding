package co.com.onboarding.sqs.listener;

import co.com.onboarding.model.user.User;
import co.com.onboarding.usecase.processuserevent.ProcessUserEventUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.function.Function;

@Log4j2
@Service
@RequiredArgsConstructor
public class SQSProcessor implements Function<Message, Mono<Void>> {

    private final ProcessUserEventUseCase processUserEventUseCase;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> apply(Message message) {
        final String messageBody = message.body();
        log.info("Mensaje SQS recibido: {}", messageBody);

        try {
            User user = objectMapper.readValue(messageBody, User.class);

            return processUserEventUseCase.processUserEvent(user)
                    .doOnSuccess(processedUser -> log.info("Usuario ID {} procesado y guardado en NoSQL.", processedUser.getId()))
                    .doOnError(e -> log.error("Error al procesar el usuario desde SQS: {}", e.getMessage(), e))
                    .then();

        } catch (JsonProcessingException e) {
            log.error("Error al deserializar el cuerpo del mensaje SQS: {}", messageBody, e);
            return Mono.empty();
        }
    }
}