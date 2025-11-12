package co.com.onboarding.consumer;

import co.com.onboarding.model.user.User;
import co.com.onboarding.model.user.gateways.UserExternalGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserExternalGatewayAdapter implements UserExternalGateway {

    private final WebClient client;

    @Override
    @CircuitBreaker(name = "findUserById")
    public Mono<User> findUserById(String id) {
        return client
                .get()
                .uri("/api/users/{id}", id)
                .retrieve()
                .bodyToMono(ReqResApiResponse.class)
                .map(ReqResApiResponse::getData)
                .map(this::toDomain);
    }

    private User toDomain(ReqResUser reqResUser) {
        if (reqResUser == null) {
            return null;
        }
        return User.builder()
                .id(reqResUser.getId())
                .email(reqResUser.getEmail())
                .firstName(reqResUser.getFirstName())
                .lastName(reqResUser.getLastName())
                .avatar(reqResUser.getAvatar())
                .build();
    }
}
