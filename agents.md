# Agent Notes

This project should be built and tested with Java 17 or Java 25.

Set Java explicitly before running sbt commands in this workspace. Java 17 is
the default local verification JDK:

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
```

Use the repository sbt launcher:

```bash
./sbt/sbt "<sbt task>"
```

## Testcontainers In Airlock

The Testcontainers-based tests require Docker. In the trusted-opencode Airlock container, do not mount or rely on the host Docker socket. Start and use the nested rootless Docker daemon with the Airlock helper:

```bash
start-rootless-docker <command>
```

For Testcontainers, pass `TESTCONTAINERS_HOST_OVERRIDE=127.0.0.1`; without it, tests may receive an unreachable mapped host such as `172.17.0.1` from the nested rootless Docker daemon.

Example targeted test command:

```bash
start-rootless-docker env \
  JAVA_HOME=/usr/lib/jvm/java-17-openjdk \
  PATH=/usr/lib/jvm/java-17-openjdk/bin:$PATH \
  TESTCONTAINERS_HOST_OVERRIDE=127.0.0.1 \
  ./sbt/sbt \
  "connector/IntegrationTest/testOnly io.teknek.arizona.spark.connector.sql.CassandraStreamingSinkSpec"
```

The update-mode streaming sink test exercises the connector's Structured Streaming Update-mode support. If it fails with `does not support Update mode`, the connector implementation or Spark compatibility needs attention.
