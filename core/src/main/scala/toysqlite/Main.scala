package toysqlite

import scala.io.StdIn

/** toy-sqlite の REPL エントリーポイント。 */
object Main {

  /** 対話型プロンプトを起動し、入力に応じてメタコマンドまたは SQL 文を実行する。
    *
    * EOF（`null`）を受信するか、`.exit` が入力されるまでループを継続する。
    *
    * @param args
    *   コマンドライン引数（現在未使用）
    */
  def main(args: Array[String]): Unit = {
    val table = new Table()
    var running = true

    while (running) {
      print("toy-sqlite > ")
      Console.out.flush()
      val line = StdIn.readLine()

      // EOF（Ctrl+D など）を受信したら終了する
      if (line == null) {
        running = false
      } else {
        val trimmed = line.trim
        if (trimmed.isEmpty()) {
          // 空行は何もせず次のプロンプトへ進む
          ()
        } else if (trimmed.startsWith(".")) {
          // ドットで始まる入力はメタコマンドとして解析・実行する
          Parser.parseMetaCommand(trimmed) match {
            case Right(MetaCommand.Exit) =>
              running = false
            case Left(ParseError.UnrecognizedMetaCommand(cmd)) =>
              println(s"Unrecognized command '$cmd.")
            case Left(err) =>
              println(s"Error: $err")
          }
        } else {
          // それ以外の入力は SQL ステートメントとして解析・実行する
          Parser.parseStatement(trimmed) match {
            case Right(stmt) =>
              table.execute(stmt) match {
                case ExecuteResult.Success(rows) =>
                  rows.foreach { row =>
                    println(s"(${row.id}, ${row.username}, ${row.email})")
                  }
                  println("Executed.")
                case ExecuteResult.TableFull =>
                  println("Error: Table full.")
              }
            case Left(ParseError.SyntaxError(msg)) =>
              println(s"Syntax error: $msg")
            case Left(ParseError.UnrecognizedStatement(stmt)) =>
              println(s"Unrecognized statement: '$stmt'")
            case Left(err) =>
              println(s"Error: $err")
          }
        }
      }
    }
  }
}
