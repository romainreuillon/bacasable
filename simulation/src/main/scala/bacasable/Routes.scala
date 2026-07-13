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

import sttp.shared.Identity
import sttp.tapir.*
import sttp.tapir.generic.auto.*
import sttp.tapir.json.circe.*
import sttp.tapir.server.ServerEndpoint
import sttp.tapir.swagger.bundle.SwaggerInterpreter
import sttp.tapir.server.netty.*
import sttp.model.*

import io.circe.generic.auto.*

object Routes:

  val loadEndpoint: PublicEndpoint[Ants.Setup, String, Long, Any] =
    endpoint.post
      .in("ants" / "load")
      .in(jsonBody[Ants.Setup])
      .out(jsonBody[Long])
      .errorOut(stringBody)

  val stepEndpoint: PublicEndpoint[Long, String, Ants.Result, Any] =
    endpoint.get
      .in("ants" / "step")
      .in(query[Long]("simulation"))
      .out(jsonBody[Ants.Result])
      .errorOut(stringBody)

  val setElevationEndpoint: PublicEndpoint[(Long, Ants.Elevation), String, Unit, Any] =
    endpoint.post
      .in("ants" / "set-elevation")
      .in(query[Long]("simulation"))
      .in(jsonBody[Ants.Elevation])
      .errorOut(stringBody)

  val closeEndpoint: PublicEndpoint[Long, String, Unit, Any] =
    endpoint.post
      .in("ants" / "close")
      .in(jsonBody[Long])
      .errorOut(stringBody)

class Endpoints:
  val simulations = collection.mutable.LongMap[Ants]()
  val id = new java.util.concurrent.atomic.AtomicLong()

  def simulation(id: Long): Ants =
    simulations.synchronized:
      simulations.getOrElse(id, throw new RuntimeException(s"Simulation ${id} not found"))

  val loadServerEndpoint: ServerEndpoint[Any, Identity] =
    Routes.loadEndpoint.serverLogicSuccessPure: l =>
      val simulation = Ants.load(l)
      val idSimulation = id.getAndIncrement()
      simulation.synchronized:
        simulations.put(idSimulation, simulation)
      idSimulation

  val stepServerEndpoint: ServerEndpoint[Any, Identity] =
    Routes.stepEndpoint.serverLogicSuccessPure: l =>
      Ants.step(simulation(l))

  val setElevationServerEndpoint: ServerEndpoint[Any, Identity] =
    Routes.setElevationEndpoint.serverLogicSuccessPure: (l, elevation) =>
      Ants.setElevation(simulation(l), elevation)

  val closeServerEndpoint: ServerEndpoint[Any, Identity] =
    Routes.closeEndpoint.serverLogicSuccessPure: l =>
      val ants =
        simulations.synchronized:
          simulations.remove(l).getOrElse(throw new RuntimeException(s"Simulation ${l} not found"))

      Ants.close(ants)

  def all = Seq(loadServerEndpoint, stepServerEndpoint, setElevationServerEndpoint, closeServerEndpoint)