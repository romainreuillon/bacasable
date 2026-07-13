package bacasable

import org.nlogo.api.LogoListBuilder
import org.nlogo.core.LogoList
import org.nlogo.headless.HeadlessWorkspace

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

object NetLogo:
  private def arrayToList(array: Array[AnyRef]): LogoList =
    val list = new LogoListBuilder
    for (o <- array)
      do
        if (o.isInstanceOf[Array[AnyRef]]) list.add(arrayToList(o.asInstanceOf[Array[AnyRef]]))
        else list.add(o)
    list.toLogoList

  private def listToCollection(list: LogoList): Seq[Any] =
    val collection = scala.collection.mutable.ArrayBuffer[Any]()
    for (o <- list.iterator)
      do
        if o.isInstanceOf[LogoList]
        then collection.addOne(listToCollection(o.asInstanceOf[LogoList]))
        else collection.addOne(o)
    collection.toSeq

  def setGlobal(workspace: HeadlessWorkspace, variable: String, value: AnyRef): Unit =
    if value.isInstanceOf[Array[AnyRef]]
    then workspace.world.setObserverVariableByName(variable, arrayToList(value.asInstanceOf[Array[AnyRef]]))
    else workspace.world.setObserverVariableByName(variable, value)

  def report(workspace: HeadlessWorkspace, variable: String): AnyRef =
    val result = workspace.report(variable)
    if result.isInstanceOf[LogoList]
    then listToCollection(result.asInstanceOf[LogoList])
    else result
  
  

