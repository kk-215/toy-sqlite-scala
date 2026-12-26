package toysqlite

/** ユーザー入力をメタコマンドまたは SQL ステートメントへ変換するパーサー。 */
object Parser {

  /** ドット（`.`）で始まるメタコマンドを解析する。
    *
    * @param input
    *   ユーザーから入力された生文字列
    * @return
    *   解析に成功した場合は [[MetaCommand]]、未知のコマンドの場合は
    *   [[ParseError.UnrecognizedMetaCommand]]
    */
  def parseMetaCommand(input: String): Either[ParseError, MetaCommand] = {
    input.trim match {
      case ".exit" => Right(MetaCommand.Exit)
      case other   => Left(ParseError.UnrecognizedMetaCommand(other))
    }
  }

  /** SQL ステートメント文字列を解析する。
    *
    * 現在サポートしている構文:
    *   - `insert <id> <username> <email>`（`id` は 0 以上の整数）
    *   - `select`
    *
    * @param input
    *   ユーザーから入力された SQL 文字列
    * @return
    *   解析に成功した場合は [[Statement]]、失敗した場合は [[ParseError]]
    */
  def parseStatement(input: String): Either[ParseError, Statement] = {
    // 前後の空白を除き、連続する空白文字でトークンに分割する
    val tokens = input.trim.split("\\s+").toList
    tokens match {
      case "insert" :: idStr :: username :: email :: Nil =>
        // ID は 0 以上の整数のみ許可する
        idStr.toIntOption match {
          case Some(id) if id >= 0 =>
            Right(Statement.Insert(Row(id, username, email)))
          case _ =>
            Left(ParseError.SyntaxError("ID must be a non-negative integer."))
        }
      // insert の引数の数が不正な場合は使い方を返す
      case "insert" :: _ =>
        Left(ParseError.SyntaxError("Usage: insert <id> <username> <email>"))
      case "select" :: Nil =>
        Right(Statement.Select)
      // 解釈できない入力は元の入力文字列をそのままエラー情報として返す
      case _ =>
        Left(ParseError.UnrecognizedStatement(input))
    }
  }
}
