
name := "bacasable"
ThisBuild / scalaVersion := "3.8.4"

def monocleVersion = "3.3.0"
def circeVersion = "0.14.15"
def tapirVersion = "1.13.25"

lazy val settings: Seq[Setting[_]] = Seq(
  resolvers += "jitpack" at "https://jitpack.io",
  resolvers += "nlogo" at "https://dl.cloudsmith.io/public/netlogo/netlogo/maven/",
  javacOptions ++= Seq("-source", "17", "-target", "17"),
  scalacOptions ++= Seq("-Xtarget:17")
)

lazy val simulation = Project(id = "simulation", base = file("simulation")) settings(settings) settings (
  libraryDependencies += "org.nlogo" % "netlogoheadless" % "7.0.3",
  libraryDependencies += "com.softwaremill.sttp.tapir" %% "tapir-netty-server-sync" % tapirVersion,
  libraryDependencies +="com.softwaremill.sttp.tapir" %% "tapir-swagger-ui-bundle" % tapirVersion,
  libraryDependencies += "com.softwaremill.sttp.tapir" %% "tapir-json-circe" % tapirVersion
)

val prefix = "/opt/docker/application/"
lazy val application = project.in(file("application")) settings (settings) dependsOn(simulation) enablePlugins (JavaServerAppPackaging) settings(
  //  daemonUserUid in Docker := None,
  //  daemonUser in Docker    := "openmoleconnect",
  //  dockerChmodType := DockerChmodType.UserGroupWriteExecute,
  //  dockerAdditionalPermissions += (DockerChmodType.UserGroupPlusExecute, "/opt/docker/bin/application"),
  //  dockerAdditionalPermissions += (DockerChmodType.UserGroupWriteExecute, "/home/demiourgos728/.openmole-connect"),
  libraryDependencies += "com.github.scopt" %% "scopt" % "4.1.0",
  Universal / mappings += {
    val file = (simulation / Compile / resourceDirectory).value / "Ants.nlogox"
    file -> "Ants.nlogox"
  },
  dockerAliases ++= Seq(dockerAlias.value.withTag(Option("latest"))),
  //Docker / mappings +=  (Compile / simulation / resourceDirectory).value -> "/opt/docker/application/Ants.nlogo",
//  Docker / mappings ++=
//    Seq(
//      (dependencyFile in client in Compile).value -> s"$prefix/webapp/js/connect-deps.js",
//      (fullOptJS in client in Compile).value.data -> s"$prefix/webapp/js/connect.js"
//    ) ++ doMapping((resourceDirectory in client in Compile).value, prefix)
//      ++ doMapping((cssFile in client in target).value, s"$prefix/webapp/css/")
//      ++ doMapping((resourceDirectory in client in Compile).value / "webapp" / "fonts", s"$prefix/webapp/fonts/"),
  Docker / packageName := "romainreuillon/bacasable",
  Docker / organization := "romainreuillon",
  dockerBaseImage := "eclipse-temurin:25-jdk"
)




