package co.com.onboarding.model.user.gateways;

import co.com.onboarding.model.user.User;
import reactor.core.publisher.Mono;

public interface UserExternalGateway {
    Mono<User> findUserById(String id);
}
