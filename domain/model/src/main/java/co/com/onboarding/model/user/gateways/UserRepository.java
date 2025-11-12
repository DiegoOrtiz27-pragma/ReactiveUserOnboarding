package co.com.onboarding.model.user.gateways;

import co.com.onboarding.model.user.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRepository {
    Mono<User> save(User user);
    Mono<User> findById(String id);
    Flux<User> findAll();
    Flux<User> findByFirstName(String firstName);
    Mono<Boolean> existsById(String id);
}
