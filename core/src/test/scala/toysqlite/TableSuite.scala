package toysqlite

class TableSuite extends munit.FunSuite {
  test("insert and select rows") {
    val table = new Table()
    val stmt1 = Parser.parseStatement("insert 1 alice alice@example.com")
    val stmt2 = Parser.parseStatement("insert 2 bobby bobby@example.com")

    assertEquals(stmt1.map(table.execute), Right(ExecuteResult.Success()))
    assertEquals(stmt2.map(table.execute), Right(ExecuteResult.Success()))

    assertEquals(
      table.execute(Statement.Select),
      ExecuteResult.Success(
        Vector(
          Row(1, "alice", "alice@example.com"),
          Row(2, "bobby", "bobby@example.com")
        )
      )
    )
  }

  test("reject negative id") {
    val result = Parser.parseStatement("insert -1 alice alice@example.com")

    assert(result.isLeft)
  }

  test("return TableFull when exceeding capacity") {
    val table = new Table(maxRows = 1)
    assertEquals(
      table.execute(Statement.Insert(Row(1, "a", "a@a"))),
      ExecuteResult.Success()
    )
    assertEquals(
      table.execute(Statement.Insert(Row(12, "b", "b@b"))),
      ExecuteResult.TableFull
    )
  }

}
