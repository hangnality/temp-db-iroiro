import Dependencies._

ThisBuild / scalaVersion     := "2.13.8"
ThisBuild / version          := "0.1.0-SNAPSHOT"
ThisBuild / organization     := "com.example"
ThisBuild / organizationName := "example"

lazy val root = (project in file("."))
  .settings(
    name := "csv-importer",
    libraryDependencies ++= Seq(
        "org.scalikejdbc" %% "scalikejdbc"          % "4.0.0",
        "mysql"           %  "mysql-connector-java" % "8.0.29",
        "ch.qos.logback"  %  "logback-classic"      % "1.2.11",

        scalaTest % Test
    )
  )

// See https://www.scala-sbt.org/1.x/docs/Using-Sonatype.html for instructions on how to publish to Sonatype.
