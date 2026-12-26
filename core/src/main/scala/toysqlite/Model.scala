package toysqlite

/** テーブルに格納する 1 行分のレコード。
  *
  * @param id
  *   行を識別する 0 以上の整数 ID
  * @param username
  *   ユーザー名
  * @param email
  *   メールアドレス
  */
final case class Row(id: Int, username: String, email: String)

/** ドット（`.`）で始まるメタコマンドを表す列挙型。 */
enum MetaCommand {

  /** REPL を終了するコマンド（`.exit`）。 */
  case Exit
}

/** 解析済みの SQL ステートメントを表す列挙型。 */
enum Statement {

  /** 指定した行をテーブルへ挿入する `insert` 文。 */
  case Insert(row: Row)

  /** テーブル内の全行を取得する `select` 文。 */
  case Select
}

/** 入力のパース時に発生するエラーを表す列挙型。 */
enum ParseError {

  /** 未知のメタコマンドが入力された場合。 */
  case UnrecognizedMetaCommand(input: String)

  /** 構文や引数の値が不正な場合。 */
  case SyntaxError(message: String)

  /** 未知の SQL ステートメントが入力された場合。 */
  case UnrecognizedStatement(input: String)
}

/** SQL ステートメントの実行結果を表す列挙型。 */
enum ExecuteResult {

  /** 実行成功。`select` など結果行がある場合は `rows` に格納する。 */
  case Success(rows: Vector[Row] = Vector.empty)

  /** テーブルが上限容量に達しており、挿入できなかった場合。 */
  case TableFull
}
