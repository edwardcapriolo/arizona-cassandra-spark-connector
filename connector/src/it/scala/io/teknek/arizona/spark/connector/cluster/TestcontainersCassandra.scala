package io.teknek.arizona.spark.connector.cluster

import org.testcontainers.cassandra.CassandraContainer
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.utility.DockerImageName

import java.time.Duration

object TestcontainersCassandra {
  def apply(image: DockerImageName): CassandraContainer = {
    val container = new CassandraContainer(image.asCompatibleSubstituteFor("cassandra"))
      .withCommand(
      "bash",
      "-c",
      "sed -i 's/^materialized_views_enabled:.*/materialized_views_enabled: true/' " +
        "/etc/cassandra/cassandra.yaml && exec /usr/local/bin/docker-entrypoint.sh cassandra -f")

    container
      .waitingFor(Wait.forLogMessage(".*Startup complete.*", 1))
      .withStartupTimeout(Duration.ofMinutes(2))
  }
}
