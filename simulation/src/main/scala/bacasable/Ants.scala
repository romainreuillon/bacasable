package bacasable

import java.util.*
import java.io.File
import org.nlogo.api.LogoListBuilder
import org.nlogo.core.LogoList
import org.nlogo.headless.HeadlessWorkspace

object Ants:

  def positionReport = "[list xcor ycor] of turtles"
  def pheromoneReport = """map [ y -> map [ x -> [chemical] of patch x y ] (range min-pxcor (max-pxcor + 1)) ] (range min-pycor (max-pycor + 1))""".stripMargin
  def foodReport =
    """map [
      |  y -> map [ x -> [food] of patch x y ] (range min-pxcor (max-pxcor + 1))
      |] (range min-pycor (max-pycor + 1))""".stripMargin

  def arrayString(array: Seq[Seq[Double]]): String = array.map(_.mkString("[", " ", "]")).mkString("[", " ", "]")

  def elevationSet =
    """
      |let y-index 0
      |
      |foreach elevation-map [
      |  row ->
      |
      |  let x-index 0
      |
      |  foreach row [
      |    value ->
      |
      |    ask patch x-index y-index [
      |      set elevation value
      |    ]
      |
      |    set x-index x-index + 1
      |  ]
      |
      |  set y-index y-index + 1
      |]""".stripMargin

  object Setup:
    case class Food(x: Double, y: Double)

  case class Setup(xSize: Int, ySize: Int, minZ: Int, maxZ: Int, food: Seq[Setup.Food], seed: Int = 42)
  case class Result(positions: Seq[Seq[Double]], pheromones: Seq[Seq[Double]], food: Seq[Seq[Double]])
  case class Elevation(elevation: Seq[Seq[Double]])

  def load(setup: Setup): Ants =
    val model = new File("Ants.nlogox")

    val initialize =
      Array(
        "clear-all",
        "set diffusion-rate 25",
        "set evaporation-rate 2",
        "set population 150",
        s"random-seed ${setup.seed}",
        s"resize-world 0 ${setup.xSize} 0 ${setup.ySize}",
        s"set food-positions ${arrayString(setup.food.map(f => Seq(f.x, f.y)))}",
        "setup-bac") //, "set acceleration " + args(1), "set deceleration " + args(2), "set max-patience " + args(3))
    val workspace = HeadlessWorkspace.newInstance
    workspace.open(model.getPath, false)
    for cmd <- initialize do workspace.command(cmd)
    Ants(workspace, minZ = setup.minZ, maxZ = setup.maxZ)

  def setElevation(ants: Ants, elevation: Elevation) =
    def normalizedElevation =
      val range = ants.maxZ - ants.minZ
      elevation.elevation.map(_.map(e => (e - ants.minZ) / range))

    val cmd  =
      s"""
        |let elevation-map ${arrayString(normalizedElevation)}
        |$elevationSet""".stripMargin

    ants.workspace.command(cmd)

  def step(ants: Ants) =
    ants.workspace.command("go")
    val positions = NetLogo.report(ants.workspace, positionReport).asInstanceOf[Seq[Seq[Double]]]
    val pheromones = NetLogo.report(ants.workspace, pheromoneReport).asInstanceOf[Seq[Seq[Double]]]
    val food = NetLogo.report(ants.workspace, foodReport).asInstanceOf[Seq[Seq[Double]]]
    Result(positions, pheromones, food)


  def close(ants: Ants): Unit =
    ants.workspace.dispose()

case class Ants(workspace: HeadlessWorkspace, minZ: Int, maxZ: Int)

