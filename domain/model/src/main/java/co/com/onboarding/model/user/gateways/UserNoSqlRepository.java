package co.com.onboarding.model.user.gateways;

import co.com.onboarding.model.user.User;
import reactor.core.publisher.Mono;

public interface UserNoSqlRepository {
    Mono<User> save(User user);
}
