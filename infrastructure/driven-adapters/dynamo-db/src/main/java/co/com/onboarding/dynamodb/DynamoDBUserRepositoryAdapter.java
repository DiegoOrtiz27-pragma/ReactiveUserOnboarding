package co.com.onboarding.dynamodb;

import co.com.onboarding.dynamodb.helper.TemplateAdapterOperations;
import co.com.onboarding.model.user.User;
import co.com.onboarding.model.user.gateways.UserNoSqlRepository; // <-- Importante
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;

@Repository
public class DynamoDBUserRepositoryAdapter extends TemplateAdapterOperations<User, String, UserEntity>
        implements UserNoSqlRepository {

    public DynamoDBUserRepositoryAdapter(DynamoDbEnhancedAsyncClient connectionFactory, ObjectMapper mapper) {
        super(connectionFactory,
                mapper,
                d -> mapper.map(d, User.class),
                "users_event_log");
    }

    @Override
    public Mono<User> save(User user) {
        return super.save(user);
    }
}