package co.com.onboarding.redis.template;

import co.com.onboarding.model.user.User;
import co.com.onboarding.model.user.gateways.UserCacheGateway;
import co.com.onboarding.redis.template.helper.ReactiveTemplateAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class UserCacheGatewayAdapter extends ReactiveTemplateAdapterOperations<
        User,
        String,
        User
        >
        implements UserCacheGateway {

    private final long ttl;

    public UserCacheGatewayAdapter(
            ReactiveRedisConnectionFactory connectionFactory,
            ObjectMapper mapper,
            @Value("${adapter.redis.ttl-seconds}") long ttlSeconds
    ) {
        super(connectionFactory, mapper, d -> mapper.map(d, User.class));
        this.ttl = ttlSeconds;
    }

    @Override
    public Mono<User> findInCache(String id) {
        return this.findById(id);
    }

    @Override
    public Mono<User> saveInCache(User user) {
        return this.save(user.getId(), user, ttl * 1000);
    }
}
