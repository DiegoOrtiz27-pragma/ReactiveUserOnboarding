package co.com.onboarding.r2dbc;

import co.com.onboarding.model.user.User;
import co.com.onboarding.model.user.gateways.UserRepository;
import co.com.onboarding.r2dbc.helper.ReactiveAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class UserRepositoryAdapter extends ReactiveAdapterOperations<
        User,
        UserData,
        String,
        UserRepositoryR2DBC
        >
        implements UserRepository {

    public UserRepositoryAdapter(UserRepositoryR2DBC repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, User.class));
    }


    @Override
    public Mono<User> save(User user) {
        return this.saveData(this.toData(user))
                .map(this::toEntity);
    }

    @Override
    public Flux<User> findByFirstName(String firstName) {
        return repository.findByFirstName(firstName)
                .map(this::toEntity);
    }

    @Override
    public Mono<Boolean> existsById(String id) {
        return repository.existsById(id);
    }
}
