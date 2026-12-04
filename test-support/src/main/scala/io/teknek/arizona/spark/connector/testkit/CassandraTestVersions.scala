package io.teknek.arizona.spark.connector.testkit

import com.datastax.oss.driver.api.core.Version

object CassandraTestVersions {
  val DSE_V6_8_3: Version = Version.parse("6.8.3")
  val DSE_V6_7_0: Version = Version.parse("6.7.0")
  val DSE_V5_1_0: Version = Version.parse("5.1.0")
  val V5_0_0: Version = Version.parse("5.0-alpha1")
  val V3_6_0: Version = Version.parse("3.6.0")
}
