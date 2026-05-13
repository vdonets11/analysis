ThisBuild / scalaVersion := "2.13.14"
ThisBuild / version := "0.1.0"

lazy val common = (project in file("common"))
  .settings(
    name := "common",
    libraryDependencies ++= Seq(
      "org.postgresql" % "postgresql" % "42.7.4",
      "org.flywaydb" % "flyway-core" % "10.21.0",
      "org.flywaydb" % "flyway-database-postgresql" % "10.21.0",
      "software.amazon.awssdk" % "s3" % "2.31.5",
      "com.anthropic" % "anthropic-java" % "2.31.0"
    ),
    dependencyOverrides += "software.amazon.awssdk" % "s3" % "2.31.5"
  )

lazy val sentiment = (project in file("sentiment"))
  .dependsOn(common)
  .settings(
    name := "sentiment",
    assembly / mainClass := Some("Main"),
    assembly / assemblyJarName := "sentiment.jar",
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test,
    libraryDependencies += "com.fasterxml.jackson.module" %% "jackson-module-scala" % "2.21.3" % Test,
  )

lazy val product = (project in file("product"))
  .dependsOn(common)
  .settings(
    name := "product",
    assembly / mainClass := Some("Main"),
    assembly / assemblyJarName := "product.jar",
    //    assembly / assemblyMergeStrategy := mergeStrategy
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test
  )

lazy val root = (project in file("."))
  .aggregate(common, sentiment, product)
  .settings(
    name := "aegis"
  )

//def mergeStrategy: String => MergeStrategy = {
//  case PathList("META-INF", _*) => MergeStrategy.discard
//  case _                        => MergeStrategy.first
//}
