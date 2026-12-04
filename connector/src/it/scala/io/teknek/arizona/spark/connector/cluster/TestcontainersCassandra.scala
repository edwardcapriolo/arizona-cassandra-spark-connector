package io.teknek.arizona.spark.connector.cluster

import org.testcontainers.cassandra.CassandraContainer
import org.testcontainers.utility.DockerImageName

object TestcontainersCassandra {
  def apply(image: DockerImageName): CassandraContainer = {
    new CassandraContainer(image).withCommand(
      "bash",
      "-c",
      "sed -i 's/^materialized_views_enabled:.*/materialized_views_enabled: true/' " +
        "/etc/cassandra/cassandra.yaml && exec /usr/local/bin/docker-entrypoint.sh cassandra -f")
  }
}
