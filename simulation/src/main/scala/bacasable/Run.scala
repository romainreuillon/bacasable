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

import sttp.model.{MediaType, StatusCode}
import sttp.shared.*
import sttp.tapir.files.*
import sttp.tapir.*
import sttp.tapir.server.*
import sttp.tapir.server.netty.NettyConfig
import sttp.model.{MediaType, StatusCode}
import sttp.shared.*
import sttp.tapir.server.netty.sync.*
import sttp.tapir.files.*
import ox.*
import sttp.tapir.server.interceptor.exception.*
import sttp.tapir.server.model.ValuedEndpointOutput

import sttp.tapir.swagger.bundle.SwaggerInterpreter

object Run:

  val options: NettySyncServerOptions =
    NettySyncServerOptions
      .customiseInterceptors
      .addInterceptor:
        ExceptionInterceptor:
          ExceptionHandler.pure: ctx =>
            val stackTrace =
              val sw = new java.io.StringWriter()
              ctx.e.printStackTrace(new java.io.PrintWriter(sw))
              sw.toString

            Some:
              ValuedEndpointOutput(
                statusCode(StatusCode.InternalServerError).and(plainBody[String]),
                stackTrace
              )
      .options


@main def run =
  val endpoints = Endpoints()
  val myEndpoints: List[AnyEndpoint] = endpoints.all.toList.map(_.endpoint)
  val swaggerEndpoints = SwaggerInterpreter().fromEndpoints[Identity](myEndpoints, "bacasable", "1.0")

  val server =
    NettySyncServer(Run.options)
      .port(8080).host("0.0.0.0")
      .addEndpoints((endpoints.all.toList ++ swaggerEndpoints).toList)
  server.startAndWait()