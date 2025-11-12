package co.com.onboarding.sqs.listener.config;

import co.com.onboarding.sqs.listener.helper.SQSListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.auth.credentials.*; // Incluye StaticCredentialsProvider
import software.amazon.awssdk.metrics.MetricPublisher;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.Message;

import java.net.URI;
import java.util.function.Function;

@Configuration
public class SQSConfig {

    // (El bean SQSListener permanece igual, ya que solo recibe el SqsAsyncClient)
    @Bean
    public SQSListener sqsListener(SqsAsyncClient client, SQSProperties properties, Function<Message, Mono<Void>> fn) {
        return SQSListener.builder()
                .client(client)
                .properties(properties)
                .processor(fn)
                .build()
                .start();
    }

    // ----------------------------------------------------------------------
    // 1. CONFIGURACIÓN PARA AMBIENTES AWS (DEV, CER, PDN, etc.)
    // La cadena de credenciales estándar funciona aquí.
    // ----------------------------------------------------------------------
    @Bean
    @Profile("!local") // Activo en cualquier perfil que NO sea 'local'
    public SqsAsyncClient configSqs(SQSProperties properties, MetricPublisher publisher) {
        return SqsAsyncClient.builder()
                .endpointOverride(resolveEndpoint(properties))
                .region(Region.of(properties.region()))
                .overrideConfiguration(o -> o.addMetricPublisher(publisher))
                .credentialsProvider(getProviderChain())
                .build();
    }

    // ----------------------------------------------------------------------
    // 2. CONFIGURACIÓN PARA LOCALSTACK (PERFIL 'local')
    // Necesita StaticCredentialsProvider con test/test.
    // ----------------------------------------------------------------------
    @Bean
    @Profile("local") // Activo ÚNICAMENTE en el perfil 'local'
    public SqsAsyncClient sqsAsyncClientLocal(
            SQSProperties properties,
            MetricPublisher publisher,
            @Value("${aws.credentials.access-key}") String accessKey,
            @Value("${aws.credentials.secret-key}") String secretKey) {

        // ESTO ES CLAVE: Forzar las credenciales 'test'/'test'
        final StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(accessKey, secretKey)
        );

        return SqsAsyncClient.builder()
                .endpointOverride(resolveEndpoint(properties))
                .region(Region.of(properties.region()))
                .overrideConfiguration(o -> o.addMetricPublisher(publisher))
                .credentialsProvider(credentialsProvider) // ⬅️ ¡La única forma de forzar credenciales!
                // No añadas .forcePathStyle(true) aquí.
                .build();
    }

    private AwsCredentialsProviderChain getProviderChain() {
        return AwsCredentialsProviderChain.builder()
                .addCredentialsProvider(EnvironmentVariableCredentialsProvider.create())
                .addCredentialsProvider(SystemPropertyCredentialsProvider.create())
                .addCredentialsProvider(WebIdentityTokenFileCredentialsProvider.create())
                .addCredentialsProvider(ProfileCredentialsProvider.create())
                .addCredentialsProvider(ContainerCredentialsProvider.builder().build())
                .addCredentialsProvider(InstanceProfileCredentialsProvider.create())
                .build();
    }

    protected URI resolveEndpoint(SQSProperties properties) {
        if (properties.endpoint() != null) {
            return URI.create(properties.endpoint());
        }
        return null;
    }
}