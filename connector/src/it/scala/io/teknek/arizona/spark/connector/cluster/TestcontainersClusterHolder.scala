/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.teknek.arizona.spark.connector.cluster

import java.net.InetSocketAddress

import com.datastax.oss.driver.api.core.Version
import _root_.io.teknek.arizona.spark.connector.util.{Logging, SerialShutdownHooks}
import org.testcontainers.utility.DockerImageName

object TestcontainersClusterHolder extends Logging {

  private val ImageName = "cassandra:5.0.2"
  private val PreinitializedImageName = "docker.io/ecapriolo/lighting-cassandra:5.0.8"
  private val CassandraVersion = Version.parse("5.0.2")
  private val PreinitializedCassandraVersion = Version.parse("5.0.8")

  SerialShutdownHooks.add("Connector test Testcontainers cluster shutdown hook", 100)(() => {
    close()
  })

  private var clusters: Map[String, Cluster] = Map.empty

  private def close(): Unit = synchronized {
    clusters.values.foreach { c =>
      try {
        c.close()
      } catch {
        case t: Throwable => logWarning(s"Closing a ${c.name} failed", t)
      }
    }
    clusters = Map.empty
  }

  def get(connectionParameters: InetSocketAddress => Map[String, String]): Cluster = synchronized {
    get(ImageName, connectionParameters)
  }

  def getPreinitialized(connectionParameters: InetSocketAddress => Map[String, String]): Cluster = synchronized {
    get(PreinitializedImageName, connectionParameters)
  }

  private def get(imageName: String, connectionParameters: InetSocketAddress => Map[String, String]): Cluster = {
    clusters.getOrElse(imageName, {
      val cassandra = TestcontainersCassandra(DockerImageName.parse(imageName))
      cassandra.start()

      val address = new InetSocketAddress(cassandra.getHost, cassandra.getMappedPort(9042))
      val testCluster = Cluster(
        "testcontainers_1",
        Seq(address),
        () => cassandra.stop(),
        _ => cassandra.execInContainer("nodetool", "flush"),
        _ => cassandra.execInContainer("nodetool", "refreshsizeestimates"),
        () => if (imageName == PreinitializedImageName) PreinitializedCassandraVersion else CassandraVersion,
        () => None,
        connectionParameters)

      clusters += imageName -> testCluster
      testCluster
    })
  }
}
