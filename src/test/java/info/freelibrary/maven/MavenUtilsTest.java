
package info.freelibrary.maven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import nu.xom.Document;
import nu.xom.ParsingException;

/**
 * Tests of {@link MavenUtils}.
 */
public class MavenUtilsTest {

    /**
     * A secret that an XXE attack would try to read.
     */
    private static final String SECRET = "do-not-leak-this";

    /**
     * A temporary folder for test files.
     */
    @Rule
    public TemporaryFolder myTempFolder = new TemporaryFolder();

    /**
     * Tests that the safe XML builder still parses ordinary Maven metadata.
     *
     * @throws ParsingException If the metadata can't be parsed
     * @throws IOException If the metadata can't be read
     */
    @Test
    public void testSafeXmlBuilderParsesMetadata() throws ParsingException, IOException {
        final String xml = "<metadata><versioning><snapshot><timestamp>20260101.120000</timestamp>"
                + "<buildNumber>7</buildNumber></snapshot></versioning></metadata>";
        final Document doc = MavenUtils.getSafeXmlBuilder().build(xml, null);

        assertEquals("7", doc.query("/metadata/versioning/snapshot/buildNumber").get(0).getValue());
    }

    /**
     * Tests that the safe XML builder refuses a document that tries to read a local file via an external entity.
     *
     * @throws IOException If the test files can't be written
     */
    @Test
    public void testSafeXmlBuilderRejectsExternalEntities() throws IOException {
        final File secret = myTempFolder.newFile("secret.txt");
        final String xml = "<!DOCTYPE metadata [<!ENTITY xxe SYSTEM \"" + secret.toURI() + "\">]>"
                + "<metadata>&xxe;</metadata>";

        Files.writeString(secret.toPath(), SECRET, StandardCharsets.UTF_8);

        try {
            final Document doc = MavenUtils.getSafeXmlBuilder().build(xml, null);

            assertFalse("External entity was resolved", doc.toXML().contains(SECRET));
            fail("A document with a DOCTYPE should have been rejected");
        } catch (final ParsingException details) {
            assertFalse(String.valueOf(details.getMessage()).contains(SECRET));
        }
    }
}
