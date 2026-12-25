package io.teknek.arizona.spark.connector.cluster

import java.net.InetSocketAddress

import com.datastax.oss.driver.api.core.Version
import org.testcontainers.cassandra.CassandraContainer
import org.testcontainers.utility.DockerImageName

object TestcontainersTwoClusterHolder {
  private val ImageName = DockerImageName.parse("cassandra:5.0.8")
  private val CassandraVersion = Version.parse("5.0.8")

  private var clusters: Option[Seq[Cluster]] = None

  def get(connectionParameters: InetSocketAddress => Map[String, String]): Seq[Cluster] = synchronized {
    clusters.getOrElse {
      val containers = Seq.fill(2)(TestcontainersCassandra(ImageName))
      containers.foreach(_.start())
      val result = containers.map { container =>
        val address = new InetSocketAddress(container.getHost, container.getMappedPort(9042))
        Cluster(
          s"testcontainers_${containers.indexOf(container) + 1}",
          Seq(address),
          () => container.stop(),
          _ => container.execInContainer("nodetool", "flush"),
          _ => container.execInContainer("nodetool", "refreshsizeestimates"),
          () => CassandraVersion,
          () => None,
          connectionParameters)
      }
      clusters = Some(result)
      result
    }
  }
}
