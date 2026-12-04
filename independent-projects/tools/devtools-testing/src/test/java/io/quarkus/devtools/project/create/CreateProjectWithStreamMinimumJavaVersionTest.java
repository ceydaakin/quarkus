package io.quarkus.devtools.project.create;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.quarkus.devtools.commands.CreateProject;
import io.quarkus.devtools.testing.registry.client.TestRegistryClientBuilder;
import io.quarkus.maven.utilities.MojoUtils;
import io.quarkus.registry.catalog.PlatformStreamCoords;

public class CreateProjectWithStreamMinimumJavaVersionTest extends MultiplePlatformBomsTestBase {

    private static final String PLATFORM_KEY = "io.test.platform";

    @BeforeAll
    public static void setup() throws Exception {
        TestRegistryClientBuilder.newInstance()
                //.debug()
                .baseDir(configDir())
                .newRegistry("registry.test.io")
                .newPlatform(PLATFORM_KEY)
                .newStream("2.0")
                .newRelease("2.0.0")
                .quarkusVersion("2.0.0")
                .addCoreMember().minimumJavaVersion("21").release()
                .stream().platform()
                .newStream("1.0")
                .newRelease("1.0.0")
                .quarkusVersion("1.0.0")
                .addCoreMember().minimumJavaVersion("17").release()
                .registry()
                .clientBuilder()
                .build();

        enableRegistryClient();
    }

    @Override
    protected String getMainPlatformKey() {
        return PLATFORM_KEY;
    }

    @Test
    public void java17IsKeptForStreamSupportingIt() throws Exception {
        assertThat(createWithJavaVersion("java17-stream-1.0", "1.0", "17")).isEqualTo("17");
    }

    @Test
    public void java17IsRaisedForStreamRequiringJava21() throws Exception {
        assertThat(createWithJavaVersion("java17-stream-2.0", "2.0", "17")).isEqualTo("21");
    }

    @Test
    public void java25IsKeptForStreamRequiringJava21() throws Exception {
        assertThat(createWithJavaVersion("java25-stream-2.0", "2.0", "25")).isEqualTo("25");
    }

    private String createWithJavaVersion(String projectName, String stream, String javaVersion) throws Exception {
        final Path projectDir = newProjectDir(projectName);
        new CreateProject(getQuarkusProject(projectDir, new PlatformStreamCoords(null, stream)))
                .groupId("org.acme")
                .artifactId("acme-app")
                .version("0.0.1-SNAPSHOT")
                .javaVersion(javaVersion)
                .extensions(Set.of())
                .noCode()
                .execute();
        return MojoUtils.readPom(projectDir.resolve("pom.xml").toFile()).getProperties()
                .getProperty("maven.compiler.release");
    }
}
