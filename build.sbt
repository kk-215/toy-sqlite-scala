val scala3 = "3.9.0"

ThisBuild / organization := "com.example"

lazy val root = project
  .in(file("."))
  .aggregate(coreJvm, coreNative)
  .settings(
    name := "toy-sqlite-scala",
    publish / skip := true
  )

lazy val core = (projectMatrix in file("core"))
  .settings(
    name := "toy-sqlite",
    libraryDependencies += "org.scalameta" %% "munit" % "1.0.3" % Test
  )
  .jvmPlatform(scalaVersions = Seq(scala3))
  .nativePlatform(
    scalaVersions = Seq(scala3),
    settings = Seq(
      nativeConfig ~= { _.withMode(scala.scalanative.build.Mode.debug) },
      libraryDependencySchemes += "org.scala-native" %% "test-interface_native0.5" % VersionScheme.EarlySemVer
    )
  )

lazy val coreJvm = core.jvm(scala3)
lazy val coreNative = core.native(scala3)
