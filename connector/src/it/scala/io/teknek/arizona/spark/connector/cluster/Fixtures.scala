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

import java.io.IOException
import java.net.{InetAddress, InetSocketAddress, Socket}

import _root_.io.teknek.arizona.spark.connector.cql.CassandraConnectorConf._
import _root_.io.teknek.arizona.spark.connector.cql.DefaultAuthConfFactory
/** Provides cluster(s) defined by one of the sub-traits. */
trait ClusterProvider {

  def cluster: Cluster

  def cluster(clusterNo: Int): Cluster
}

/** Encapsulates cluster configuration. Sub-traits provide a configuration objects that define clusters.
  *
  * Integration tests that share the same fixture, share the same process during execution.
  *
  * Callers are purposefully denied an ability to configure clusters on spot. Creating many different configurations
  * would result in additional time wasted for bootstrapping clusters (as every configuration needs cluster bootstrap
  * and eventually teardown). Desired usage pattern is utilizing one of the following predefined fixtures.
  *
  * For the same reason, please think twice before adding another [[Fixture]] sub-trait. */
sealed trait Fixture extends ClusterProvider {
  protected[cluster] def connectionParameters(address: InetSocketAddress): Map[String, String]
}

sealed trait SingleClusterFixture extends Fixture

/** Most of the integration tests use this cluster configuration. It has no auth configured. Reuse this cluster config
  * whenever is is possible. */
trait DefaultCluster extends SingleClusterFixture {
  override def cluster: Cluster = TestcontainersClusterHolder.get(connectionParameters)

  override def cluster(c: Int): Cluster = if (c == 0) cluster else
    throw new IllegalArgumentException(s"This provider defines only one cluster, cluster $c does not exist")

  protected[cluster] override def connectionParameters(address: InetSocketAddress): Map[String, String] =
    DefaultCluster.defaultConnectionParameters(address)
}

/** Single-node fixture backed by the preinitialized Cassandra image. */
trait PreinitializedCluster extends SingleClusterFixture {
  override def cluster: Cluster = TestcontainersClusterHolder.getPreinitialized(connectionParameters)

  override def cluster(c: Int): Cluster = if (c == 0) cluster else
    throw new IllegalArgumentException(s"This provider defines only one cluster, cluster $c does not exist")

  protected[cluster] override def connectionParameters(address: InetSocketAddress): Map[String, String] =
    DefaultCluster.defaultConnectionParameters(address)
}

/** Single-node fixture backed by the preinitialized Cassandra image. */
trait PreinitializedCluster extends SingleClusterFixture {
  private[cluster] final override val configs: Seq[CcmConfig] = Seq(defaultConfig)

  override def cluster: Cluster = TestcontainersClusterHolder.getPreinitialized(connectionParameters)

  override def cluster(c: Int): Cluster = if (c == 0) cluster else
    throw new IllegalArgumentException(s"This provider defines only one cluster, cluster $c does not exist")

  protected[cluster] override def connectionParameters(address: InetSocketAddress): Map[String, String] =
    DefaultCluster.defaultConnectionParameters(address)
}

object DefaultCluster {
  def defaultConnectionParameters(address: InetSocketAddress): Map[String, String] = {
    val host = address.getHostString
    val port = address.getPort.toString
    Map(
      ConnectionHostParam.name -> host,
      ConnectionPortParam.name -> port,
      LocalDCParam.name -> "datacenter1"
    )
  }
}

/** SSL enabled cluster configuration. It has no auth configured. */
trait SSLCluster extends DefaultCluster

/** SSL enabled cluster configuration with auth configured. */
trait AuthCluster extends DefaultCluster

object AuthCluster {
  def defaultConnectionParameters(): Map[String, String] = {
    Map(
      DefaultAuthConfFactory.UserNameParam.name -> "cassandra",
      DefaultAuthConfFactory.PasswordParam.name -> "cassandra"
    )
  }
}

/** DSE single node cluster with SearchAnalytics workload. Enables tests that utilize Search specific features. */
trait DseSearchAnalyticsCluster extends DefaultCluster

/** A fixture that bootstraps two separate clusters with one node each. */
trait TwoClustersWithOneNode extends Fixture {
  override def cluster: Cluster = cluster(0)

  protected[cluster] override def connectionParameters(address: InetSocketAddress): Map[String, String] =
    DefaultCluster.defaultConnectionParameters(address)

  override def cluster(c: Int): Cluster = TestcontainersTwoClusterHolder.get(DefaultCluster.defaultConnectionParameters)(c)
}

/** A fixture that bootstraps on single cluster with two nodes. */
trait TwoNodeCluster extends SingleClusterFixture {
  override def cluster: Cluster = TestcontainersTwoNodeClusterHolder.get(TwoNodeCluster.connectionParameters)

  override def cluster(c: Int): Cluster = if (c == 0) cluster else
    throw new IllegalArgumentException(s"This provider defines only one cluster, cluster $c does not exist")

  protected[cluster] override def connectionParameters(address: InetSocketAddress): Map[String, String] =
    DefaultCluster.defaultConnectionParameters(address)
}

object TwoNodeCluster {
  def connectionParameters(addresses: Seq[InetSocketAddress]): Map[String, String] = {
    Map(
      ConnectionHostParam.name -> addresses.map(address => s"${address.getHostString}:${address.getPort}").mkString(","),
      LocalDCParam.name -> "datacenter1")
  }
}

trait CETCluster extends DefaultCluster

trait CSTCluster extends DefaultCluster

trait PSTCluster extends DefaultCluster

/** Fixture marker that instructs test framework to execute the marked test within a separated process/JVM. */
trait SeparateJVM extends Fixture
