package co.com.onboarding.api;

import co.com.onboarding.model.user.User;
import co.com.onboarding.usecase.user.UserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class Handler {

    private final UserUseCase userUseCase;

    public Mono<ServerResponse> createUser(ServerRequest serverRequest) {
        String id = serverRequest.pathVariable("id");
        return userUseCase.createUser(id)
                .flatMap(user -> ServerResponse
                        .created(URI.create("/users/" + user.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user)
                )
                .onErrorResume(e -> ServerResponse.status(HttpStatus.BAD_REQUEST).bodyValue("Error: " + e.getMessage()));
    }

    public Mono<ServerResponse> findUserById(ServerRequest serverRequest) {
        String id = serverRequest.pathVariable("id");

        return userUseCase.getUserById(id)
                .flatMap(user -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(user)
                )
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findUsers(ServerRequest serverRequest) {
        Optional<String> name = serverRequest.queryParam("name");

        Mono<List<User>> userListMono;

        userListMono = name.map(s -> userUseCase.getUsersByFirstName(s).collectList()).orElseGet(() -> userUseCase.getAllUsers().collectList());

        return userListMono
                .flatMap(users -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(users)
                )
                .switchIfEmpty(ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).bodyValue(List.of()));
    }
}
