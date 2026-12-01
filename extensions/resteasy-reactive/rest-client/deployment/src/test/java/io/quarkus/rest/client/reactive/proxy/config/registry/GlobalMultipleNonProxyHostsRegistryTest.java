package io.quarkus.rest.client.reactive.proxy.config.registry;

import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.rest.client.reactive.proxy.AbstractGlobalNonProxyTest;
import io.quarkus.test.QuarkusExtensionTest;

public class GlobalMultipleNonProxyHostsRegistryTest extends AbstractGlobalNonProxyTest {

    @RegisterExtension
    static final QuarkusExtensionTest config = config(
            "global-multiple-non-proxy-hosts-registry-test-application.properties");

}
