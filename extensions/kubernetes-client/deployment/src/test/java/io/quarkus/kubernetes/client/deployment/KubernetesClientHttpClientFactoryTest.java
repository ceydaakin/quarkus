package io.quarkus.kubernetes.client.deployment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.vertx5.Vertx5HttpClient;
import io.quarkus.test.QuarkusExtensionTest;

/**
 * The HTTP client factory service file of the fabric8 Vert.x 5 HTTP client must be targeted for removal from an
 * artifact that is actually part of the application model, otherwise the build logs a warning.
 */
public class KubernetesClientHttpClientFactoryTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .overrideConfigKey("quarkus.kubernetes-client.devservices.enabled", "false")
            .setLogRecordPredicate(record -> record.getMessage() != null
                    && record.getMessage().contains("Could not remove configured resources"))
            .assertLogRecords(records -> assertEquals(List.of(), records.stream().map(r -> r.getMessage()).toList()));

    @Inject
    KubernetesClient client;

    @Test
    public void clientUsesVertx5HttpClient() {
        assertInstanceOf(Vertx5HttpClient.class, client.getHttpClient());
    }
}
