package com.example.chess

enum class PieceColor {
  WHITE,
  BLACK;

  fun opponent(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val displayName: String, val value: Int) {
  PAWN('p', "pawn", 100),
  KNIGHT('n', "knight", 320),
  BISHOP('b', "bishop", 330),
  ROOK('r', "rook", 500),
  QUEEN('q', "queen", 900),
  KING('k', "king", 20000);

  fun toFenChar(color: PieceColor): Char =
    if (color == PieceColor.WHITE) fenChar.uppercaseChar() else fenChar
}

data class Piece(val color: PieceColor, val type: PieceType)

data class ChessMove(
  val from: Int,
  val to: Int,
  val promotion: PieceType? = null,
  val isEnPassant: Boolean = false,
  val isCastleKingside: Boolean = false,
  val isCastleQueenside: Boolean = false,
) {
  fun toCoordinateText(): String = "${squareName(from)} to ${squareName(to)}"
}

enum class EngineStrength(val label: String, val maxDepth: Int, val timeBudgetMs: Long) {
  EASY("Easy", 2, 180L),
  MEDIUM("Medium", 4, 500L),
  STRONG("Strong", 6, 950L),
}

enum class GameStatus {
  PLAYING,
  CHECK,
  CHECKMATE,
  STALEMATE,
}

data class ChessPosition(
  val board: List<Piece?>,
  val turn: PieceColor,
  val castlingRights: Int,
  val enPassantSquare: Int,
  val halfmoveClock: Int,
  val fullmoveNumber: Int,
  val lastMove: ChessMove? = null,
  val status: GameStatus = GameStatus.PLAYING,
)

data class EngineAdvice(
  val moveText: String = "",
  val suggestedMove: ChessMove? = null,
  val tip: String = "",
  val isThinking: Boolean = false,
)

fun squareName(square: Int): String {
  val file = ('a'.code + (square % 8)).toChar()
  val rank = ('1'.code + (square / 8)).toChar()
  return "$file$rank"
}

fun parseSquareName(name: String): Int {
  if (name.length != 2) return -1
  val file = name[0] - 'a'
  val rank = name[1] - '1'
  if (file !in 0..7 || rank !in 0..7) return -1
  return rank * 8 + file
}
