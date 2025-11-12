package co.com.onboarding.usecase.user;

import co.com.onboarding.model.user.User;
import co.com.onboarding.model.user.gateways.UserCacheGateway;
import co.com.onboarding.model.user.gateways.UserEventGateway;
import co.com.onboarding.model.user.gateways.UserExternalGateway;
import co.com.onboarding.model.user.gateways.UserRepository;
import co.com.onboarding.usecase.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UserUseCase {

    private final UserRepository userRepository;
    private final UserExternalGateway userExternalGateway;
    private final UserCacheGateway userCacheGateway;
    private final UserEventGateway userEventGateway;

    public Mono<User> createUser(String id) {
        // flatMap se usa para encadenar operaciones reactivas (que devuelven Mono/Flux)
        return userRepository.existsById(id)
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return userRepository.findById(id);
                    } else {
                        return userExternalGateway.findUserById(id)
                                .flatMap(userRepository::save)
                                .flatMap(savedUser ->
                                        userEventGateway.sendUserCreatedEvent(savedUser)
                                                .thenReturn(savedUser)
                                );
                    }
                });
    }

    public Mono<User> getUserById(String id) {
        return userCacheGateway.findInCache(id)
                // switchIfEmpty: Si no está en caché, ejecutamos la siguiente lógica
                .switchIfEmpty(
                        userRepository.findById(id)
                                .flatMap(userFromDb -> userCacheGateway.saveInCache(userFromDb)
                                        .thenReturn(userFromDb))
                                .switchIfEmpty(Mono.error(new UserNotFoundException("Usuario con id " + id + " no existe")))
                );
    }

    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Flux<User> getUsersByFirstName(String firstName) {
        return userRepository.findByFirstName(firstName);
    }
}