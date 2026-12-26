package toysqlite

import scala.collection.mutable.ArrayBuffer

final class Table(maxRows: Int = 1000) {
  private val rows = ArrayBuffer.empty[Row]

  def execute(statement: Statement): ExecuteResult = {
    statement match {
      case Statement.Insert(row) =>
        if (rows.size >= maxRows) {
          ExecuteResult.TableFull
        } else {
          rows += row
          ExecuteResult.Success()
        }
      case Statement.Select =>
        ExecuteResult.Success(rows.toVector)
    }
  }
}
