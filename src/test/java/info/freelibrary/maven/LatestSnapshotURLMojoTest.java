
package info.freelibrary.maven;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.junit.Ignore;
import org.junit.Test;

/**
 * A test of the {@link LatestSnapshotURLMojo}.
 */
@Ignore // Needs network access and a third-party snapshot that will eventually be removed; run it manually
public class LatestSnapshotURLMojoTest extends BetterAbstractMojoTestCase {

    /**
     * The output we expect to see in our logging.
     */
    private static final String EXPECTED_VALUE =
            "Setting System property (snapshot.url = https://central.sonatype.com/repository/maven-snapshots/";

    /**
     * The POM file being used by the tests.
     */
    private static final File POM = new File("src/test/resources/test-pom.xml");

    /**
     * Tests running the {@link LatestSnapshotURLMojo}.
     *
     * @throws Exception If there is trouble running the test
     */
    @Test
    public void testMojoGoal() throws Exception {
        final Properties props = getProperties(LatestSnapshotURLMojo.Config.SNAPSHOT_ARTIFACT,
                "vertx-core", LatestSnapshotURLMojo.Config.SNAPSHOT_GROUP, "io.vertx",
                LatestSnapshotURLMojo.Config.SNAPSHOT_VERSION, "5.3.0-SNAPSHOT");
        final ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        final PrintStream standardErrorStream = System.err;

        try (PrintStream logStream = new PrintStream(byteStream)) {
            System.setErr(logStream); // Kidnap our System.err so we can check it for our expected property

            lookupConfiguredMojo(POM, props, "set-snapshot-url").execute();
            assertTrue(byteStream.toString(StandardCharsets.UTF_8).contains(EXPECTED_VALUE));
        } finally {
            System.setErr(standardErrorStream);
        }
    }

}
