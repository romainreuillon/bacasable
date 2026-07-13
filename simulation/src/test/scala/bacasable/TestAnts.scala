package bacasable

/*
 * Copyright (C) 2026 Romain Reuillon
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

@main def testAnts =
  val world = Seq.fill(100)(Seq.fill(100)(0.0))

  val setup = Ants.Setup(
    xSize = 100,
    ySize = 100,
    food = Seq(Ants.Setup.Food(20, 20), Ants.Setup.Food(80, 80)),
    seed = 42
  )

  val ants = Ants.load(setup)
  Ants.setElevation(ants, Ants.Elevation(world))

  for i <- 1 to 100 do Ants.step(ants)

  val result = Ants.step(ants)

  println(s"Positions: ${result.positions.map(_.mkString("[", ", ", "]")).mkString("[", ", ", "]")}")
  println(s"Pheromones: ${result.pheromones.map(_.mkString("[", ", ", "]")).mkString("[", ", ", "]")}")
  println(s"Food: ${result.food.map(_.mkString("[", ", ", "]")).mkString("[", ", ", "]")}")

  Ants.close(ants)
