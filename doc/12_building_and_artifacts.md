# Documentation

## Building

### Scala Versions
This release builds against Scala 2.13, matching Spark 4.2.1.

The build and published artifacts require Java 17 or Java 25.

### Building The Main Artifacts

All artifacts are generated to the standard output directories based on the Scala binary version you use.

In the root directory run:

    sbt/sbt package

The library package jars will be generated to:

    arizona-spark-connector/connector/target/scala-{binary.version}/
    arizona-spark-connector/driver/target/scala-{binary.version}/

The command generates also The Assembly Jar discussed below.

### Building The Assembly Jar

The Assembly Jar is built by the `sbt/sbt package` command mentioned above and by the dedicated 
command `sbt/sbt assembly`.

In the root directory run:

    sbt/sbt assembly

A fat jar with `assembly` suffix will be generated to:

    arizona-spark-connector/connector/target/scala-{binary.version}/

The jar contains the Spark Cassandra Connector and its dependencies. Some of the dependencies are shaded to avoid 
classpath conflicts.  
It is recommended to use the main artifact when possible.

[Next - The Spark Shell](13_spark_shell.md)    
