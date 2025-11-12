package co.com.onboarding.model.user.gateways;

import co.com.onboarding.model.user.User;
import reactor.core.publisher.Mono;

public interface UserEventGateway {
    Mono<Void> sendUserCreatedEvent(User user);
}
