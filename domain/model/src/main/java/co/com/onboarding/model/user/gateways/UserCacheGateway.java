package co.com.onboarding.model.user.gateways;

import co.com.onboarding.model.user.User;
import reactor.core.publisher.Mono;

public interface UserCacheGateway {
    Mono<User> findInCache(String id);
    Mono<User> saveInCache(User user);
}