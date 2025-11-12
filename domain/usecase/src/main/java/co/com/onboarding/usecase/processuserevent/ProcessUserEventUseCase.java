package co.com.onboarding.usecase.processuserevent;

import co.com.onboarding.model.user.User;
import co.com.onboarding.model.user.gateways.UserNoSqlRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ProcessUserEventUseCase {

    private final UserNoSqlRepository userNoSqlRepository;

    public Mono<User> processUserEvent(User user) {
        User upperCaseUser = user.toBuilder()
                .firstName(user.getFirstName().toUpperCase())
                .lastName(user.getLastName().toUpperCase())
                .email(user.getEmail().toUpperCase())
                .build();

        return userNoSqlRepository.save(upperCaseUser);
    }
}
