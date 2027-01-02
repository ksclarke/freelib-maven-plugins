
package info.freelibrary.maven;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

import javax.tools.ToolProvider;

import org.jspecify.annotations.Nullable;
import org.junit.Test;

import info.freelibrary.maven.MediaTypeMojo.Config;

/**
 * A test of the {@link MimeTypeMojo}.
 */
public class MediaTypeMojoTest extends BetterAbstractMojoTestCase {

    /**
     * The POM file being used by the tests.
     */
    private static final File POM = new File("src/test/resources/test-pom.xml");

    /**
     * The generated sources directory path used in the tests.
     */
    private static final String TEST_GEN_SRC = new File("src/test/generated").getAbsolutePath();

    /**
     * The package name used in the tests.
     */
    private static final String TEST_PACKAGE = "info.freelibrary.maven";

    /**
     * Tests running the {@link MediaTypeMojo}.
     *
     * @throws Exception If there is trouble running the test
     */
    @Test
    public void testMojoGoal() throws Exception {
        final Properties props = getProperties(Config.PACKAGE, TEST_PACKAGE, Config.GEN_SRC, TEST_GEN_SRC);
        final File mediaTypeFile = new File("src/test/generated/info/freelibrary/maven/MediaType.java");

        // Run our test of the mojo
        lookupConfiguredMojo(POM, props, MojoNames.GENERATE_MEDIATYPE).execute();

        // Check to see that the generated file exists
        assertTrue(mediaTypeFile.exists());

        // Test the that test artifact has been cleaned up
        assertTrue(mediaTypeFile.delete());
    }

    /**
     * Tests the media types that the generated class gets from URIs, by compiling it and calling its parse method.
     *
     * @throws Exception If there is trouble generating, compiling or calling the class
     */
    @Test
    public void testGeneratedParse() throws Exception {
        // Each line has a URI, a hint and the expected media type; a dash means there isn't one. A host isn't a file
        // name, and only a generic type is used when a hint doesn't match any of an extension's types. An m4a file may
        // be AAC or ALAC, which are both in an MP4 container, so its type is the container's.
        final String none = "-";
        final String tests = """
            https://example.org/a/i.jpg - image/jpeg
            https://example.org/a/I.JPG?w=1.5#xywh=0,0,1,1 image image/jpeg
            http:/thing.com/image.jpg - image/jpeg
            urn:example:image.jpg - image/jpeg
            image.jpg - image/jpeg
            image/jpeg - image/jpeg
            https://example.org/iipsrv.fcgi?IIIF=/a.tif/full/max/0/default.jpg image image/jpeg
            https://example.org - -
            https://example.com image -
            https://example.org/ - -
            https://example.com/a - -
            https://example.com/a.b/c - -
            https://example.net/a?next=https://example.org - -
            https://example.net/proxy/https://example.org - -
            https://example.org/a.mp4 - audio/mp4
            https://example.org/a.mp4 audio audio/mp4
            https://example.org/a.mp4 video video/mp4
            https://example.org/a.mp4 image -
            https://example.org/a.pdf image application/pdf
            https://example.org/a.m4a - audio/mp4
            https://example.org/a.m4a audio audio/mp4
            audio/alac - audio/alac
            https://example.org/a.glb model model/gltf-binary
            https://example.org/a.GLB - model/gltf-binary
            https://example.org/a.gltf model model/gltf+json
            https://example.org/a.obj model model/obj
            https://example.org/a.mtl model model/mtl
            https://example.org/a.stl model model/stl
            https://example.org/a.3mf model model/3mf
            https://example.org/a.usdz model model/vnd.usdz+zip
            https://example.org/a.step model model/step
            https://example.org/a.x3d model model/x3d+xml
            """;
        final Path dir = Files.createTempDirectory("media-type");
        final Properties props =
                getProperties(Config.PACKAGE, TEST_PACKAGE, Config.GEN_SRC, dir.toFile().getAbsolutePath());
        final URL jspecify = Nullable.class.getProtectionDomain().getCodeSource().getLocation();
        final Path source = dir.resolve("info/freelibrary/maven/MediaType.java");

        lookupConfiguredMojo(POM, props, MojoNames.GENERATE_MEDIATYPE).execute();
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, "-cp",
                Path.of(jspecify.toURI()).toString(), "-d", dir.toString(), source.toString()));

        try (URLClassLoader loader = new URLClassLoader(new URL[] { dir.toUri().toURL() }, null)) {
            final Method parse = loader.loadClass(TEST_PACKAGE + ".MediaType").getMethod("parse", String.class,
                    String.class);

            for (final String test : tests.lines().toList()) {
                final String[] parts = test.split(" ");
                final Object hint = none.equals(parts[1]) ? null : parts[1];
                final Optional<?> result = (Optional<?>) parse.invoke(null, parts[0], hint);

                assertEquals(test, parts[2], result.map(Object::toString).orElse(none));
            }
        } finally {
            org.codehaus.plexus.util.FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
