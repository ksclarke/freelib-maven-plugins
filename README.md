# freelib-maven-plugins <br>[![Project Status: Active – The project is being actively developed.](https://www.repostatus.org/badges/latest/active.svg)](https://www.repostatus.org/#active) ![Maven Build](https://github.com/ksclarke/freelib-maven-plugins/workflows/Maven%20PR%20Build/badge.svg) [![Maven](https://img.shields.io/maven-metadata/v/https/repo1.maven.org/maven2/info/freelibrary/freelib-maven-plugins/maven-metadata.xml.svg?colorB=brightgreen)](https://search.maven.org/artifact/info.freelibrary/freelib-maven-plugins) [![Javadocs](https://javadoc.io/badge2/info.freelibrary/freelib-maven-plugins/latest/javadoc.svg)](https://javadoc.io/doc/info.freelibrary/freelib-maven-plugins/latest/index.html)

This project is a small collection of Maven plugin goals for setting build properties, generating source code, and
other build chores. All of the goals are thread-safe, so they can be used in parallel (`mvn -T`) builds.

## Requirements

* JDK 21 or later
* Maven 3.9.0 or later

These requirements apply both to building this project and to using its plugins in another project.

## Goals

| Goal | What it does |
|------|--------------|
| `set-uuid-property` | Sets a build property (`uuid`, by default) to a random UUID, or to a UUID you supply. |
| `set-cpumem-properties` | Sets the `system.cores`, `system.free.memory` and `system.total.memory` build properties from the build machine. |
| `check-file-set-property` | Sets build properties depending on whether a file exists or is missing. |
| `set-snapshot-url` | Sets the `snapshot.url` build property to the jar URL of an artifact's latest snapshot. The repository defaults to `https://central.sonatype.com/repository/maven-snapshots`. |
| `set-file-perms` | Sets POSIX file permissions on one or more files, such as scripts created by the build. |
| `generate-codes` | Generates a Java class of message-code constants from XML resource bundles, so messages can be looked up by code. |
| `generate-mediatype` | Generates a `MediaType` enum of known media (MIME) types and their file extensions. |
| `configure-logging` | Sets the log level of Maven's own loggers (`error`, by default) to quiet the build. |
| `read-logging-properties` | Loads `java.util.logging` configuration from a `logging.properties` file in the project's resources. |
| `template-init` | Initializes a new module from a multi-module project template. |

## Usage

Add the plugin to your project's POM and bind the goals you want to run. For example, to set a `build.id` property to
a UUID at the start of each build:

```xml
<plugin>
  <groupId>info.freelibrary</groupId>
  <artifactId>freelib-maven-plugins</artifactId>
  <version>${freelib.maven.version}</version>
  <executions>
    <execution>
      <id>set-build-id</id>
      <goals>
        <goal>set-uuid-property</goal>
      </goals>
      <configuration>
        <name>build.id</name>
      </configuration>
    </execution>
  </executions>
</plugin>
```

Replace `${freelib.maven.version}` with the latest release version shown in the Maven badge above. Most goals have a
default lifecycle phase, so an execution only needs to name the goal; `set-file-perms` and `configure-logging`
don't, so give their executions a `<phase>`. For the configuration options of each
goal, see the [Javadocs](https://javadoc.io/doc/info.freelibrary/freelib-maven-plugins/latest/index.html).

## How to Build

To build the project, type:

    git clone https://github.com/ksclarke/freelib-maven-plugins.git
    cd freelib-maven-plugins
    mvn install

The compiled classes target the JDK that runs the build. A jar built with JDK 25, for instance, requires Java 25 to
run. Releases are built with JDK 21.

## Contact

If you encounter a problem or have a feature to suggest, submit it to the [issue queue](https://github.com/ksclarke/freelib-maven-plugins/issues "GitHub Issues Queue"). Thanks for your interest in this project.
