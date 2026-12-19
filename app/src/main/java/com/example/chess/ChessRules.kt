package com.example.chess

import kotlin.math.abs

object ChessRules {
  const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

  const val CASTLE_WK = 1
  const val CASTLE_WQ = 2
  const val CASTLE_BK = 4
  const val CASTLE_BQ = 8

  private val KNIGHT_OFFSETS =
    arrayOf(
      intArrayOf(1, 2),
      intArrayOf(2, 1),
      intArrayOf(2, -1),
      intArrayOf(1, -2),
      intArrayOf(-1, -2),
      intArrayOf(-2, -1),
      intArrayOf(-2, 1),
      intArrayOf(-1, 2),
    )

  private val KING_OFFSETS =
    arrayOf(
      intArrayOf(1, 0),
      intArrayOf(1, 1),
      intArrayOf(0, 1),
      intArrayOf(-1, 1),
      intArrayOf(-1, 0),
      intArrayOf(-1, -1),
      intArrayOf(0, -1),
      intArrayOf(1, -1),
    )

  private val BISHOP_DIRS =
    arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))
  private val ROOK_DIRS =
    arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))

  fun initialPosition(): ChessPosition = parseFen(STARTING_FEN)!!

  fun parseFen(rawFen: String): ChessPosition? {
    val parts = rawFen.trim().split(Regex("\\s+"))
    if (parts.size < 2) return null

    val ranks = parts[0].split('/')
    if (ranks.size != 8) return null

    val board = MutableList<Piece?>(64) { null }
    for (fenRankIdx in 0..7) {
      val rankStr = ranks[fenRankIdx]
      val boardRank = 7 - fenRankIdx
      var file = 0
      for (ch in rankStr) {
        if (ch in '1'..'8') {
          file += (ch - '0')
        } else {
          if (file > 7) return null
          val piece = pieceFromFenChar(ch) ?: return null
          board[boardRank * 8 + file] = piece
          file++
        }
      }
      if (file != 8) return null
    }

    val turn =
      when (parts[1]) {
        "w" -> PieceColor.WHITE
        "b" -> PieceColor.BLACK
        else -> return null
      }

    var castling = 0
    val castlingStr = parts.getOrElse(2) { "-" }
    if (castlingStr != "-") {
      for (c in castlingStr) {
        when (c) {
          'K' -> castling = castling or CASTLE_WK
          'Q' -> castling = castling or CASTLE_WQ
          'k' -> castling = castling or CASTLE_BK
          'q' -> castling = castling or CASTLE_BQ
          else -> return null
        }
      }
    }

    val epStr = parts.getOrElse(3) { "-" }
    val epSq =
      if (epStr == "-") {
        -1
      } else {
        parseSquareName(epStr).also { if (it == -1) return null }
      }

    val halfmove = parts.getOrNull(4)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val fullmove = parts.getOrNull(5)?.toIntOrNull()?.coerceAtLeast(1) ?: 1

    val arr = board.toTypedArray()
    if (findKing(arr, PieceColor.WHITE) == -1 || findKing(arr, PieceColor.BLACK) == -1) {
      return null
    }

    val basePos =
      ChessPosition(
        board = board,
        turn = turn,
        castlingRights = castling,
        enPassantSquare = epSq,
        halfmoveClock = halfmove,
        fullmoveNumber = fullmove,
      )
    val status = computeStatus(basePos)
    return basePos.copy(status = status)
  }

  fun toFen(pos: ChessPosition, includeCounters: Boolean = true): String {
    val sb = StringBuilder()
    for (rank in 7 downTo 0) {
      var empty = 0
      for (file in 0..7) {
        val piece = pos.board[rank * 8 + file]
        if (piece == null) {
          empty++
        } else {
          if (empty > 0) {
            sb.append(empty)
            empty = 0
          }
          sb.append(piece.type.toFenChar(piece.color))
        }
      }
      if (empty > 0) sb.append(empty)
      if (rank > 0) sb.append('/')
    }
    sb.append(' ').append(if (pos.turn == PieceColor.WHITE) 'w' else 'b')
    sb.append(' ')
    if (pos.castlingRights == 0) {
      sb.append('-')
    } else {
      if ((pos.castlingRights and CASTLE_WK) != 0) sb.append('K')
      if ((pos.castlingRights and CASTLE_WQ) != 0) sb.append('Q')
      if ((pos.castlingRights and CASTLE_BK) != 0) sb.append('k')
      if ((pos.castlingRights and CASTLE_BQ) != 0) sb.append('q')
    }
    sb.append(' ')
    sb.append(if (pos.enPassantSquare == -1) "-" else squareName(pos.enPassantSquare))
    if (includeCounters) {
      sb.append(' ').append(pos.halfmoveClock).append(' ').append(pos.fullmoveNumber)
    }
    return sb.toString()
  }

  fun findKing(board: Array<Piece?>, color: PieceColor): Int {
    for (i in 0..63) {
      val p = board[i]
      if (p != null && p.color == color && p.type == PieceType.KING) return i
    }
    return -1
  }

  fun isInCheck(board: Array<Piece?>, color: PieceColor): Boolean {
    val kingSq = findKing(board, color)
    if (kingSq == -1) return false
    return isSquareAttacked(board, kingSq, color.opponent())
  }

  fun isSquareAttacked(board: Array<Piece?>, square: Int, byColor: PieceColor): Boolean {
    val file = square % 8
    val rank = square / 8

    // Pawn attacks
    val pawnRank = if (byColor == PieceColor.WHITE) rank - 1 else rank + 1
    if (pawnRank in 0..7) {
      for (df in intArrayOf(-1, 1)) {
        val pf = file + df
        if (pf in 0..7) {
          val p = board[pawnRank * 8 + pf]
          if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
        }
      }
    }

    // Knight attacks
    for (d in KNIGHT_OFFSETS) {
      val nf = file + d[0]
      val nr = rank + d[1]
      if (nf in 0..7 && nr in 0..7) {
        val p = board[nr * 8 + nf]
        if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
      }
    }

    // King attacks
    for (d in KING_OFFSETS) {
      val kf = file + d[0]
      val kr = rank + d[1]
      if (kf in 0..7 && kr in 0..7) {
        val p = board[kr * 8 + kf]
        if (p != null && p.color == byColor && p.type == PieceType.KING) return true
      }
    }

    // Bishop / Queen diagonal rays
    for (d in BISHOP_DIRS) {
      var cf = file + d[0]
      var cr = rank + d[1]
      while (cf in 0..7 && cr in 0..7) {
        val p = board[cr * 8 + cf]
        if (p != null) {
          if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
            return true
          }
          break
        }
        cf += d[0]
        cr += d[1]
      }
    }

    // Rook / Queen orthogonal rays
    for (d in ROOK_DIRS) {
      var cf = file + d[0]
      var cr = rank + d[1]
      while (cf in 0..7 && cr in 0..7) {
        val p = board[cr * 8 + cf]
        if (p != null) {
          if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
            return true
          }
          break
        }
        cf += d[0]
        cr += d[1]
      }
    }

    return false
  }

  fun generateLegalMoves(pos: ChessPosition): List<ChessMove> {
    val board = pos.board.toTypedArray()
    val pseudo = generatePseudoLegalMoves(board, pos.turn, pos.castlingRights, pos.enPassantSquare)
    val legal = ArrayList<ChessMove>(pseudo.size)
    for (move in pseudo) {
      val nextBoard = board.copyOf()
      applyMoveToArray(nextBoard, move, pos.turn)
      if (!isInCheck(nextBoard, pos.turn)) {
        legal.add(move)
      }
    }
    return legal
  }

  fun legalMovesFromSquare(pos: ChessPosition, fromSquare: Int): List<ChessMove> {
    val piece = pos.board.getOrNull(fromSquare) ?: return emptyList()
    if (piece.color != pos.turn) return emptyList()
    return generateLegalMoves(pos).filter { it.from == fromSquare }
  }

  fun applyMove(pos: ChessPosition, move: ChessMove): ChessPosition {
    val boardArr = pos.board.toTypedArray()
    val movingPiece = boardArr[move.from] ?: return pos
    val captured = boardArr[move.to]

    val finalMove =
      if (
        movingPiece.type == PieceType.PAWN &&
          move.promotion == null &&
          ((movingPiece.color == PieceColor.WHITE && move.to / 8 == 7) ||
            (movingPiece.color == PieceColor.BLACK && move.to / 8 == 0))
      ) {
        move.copy(promotion = PieceType.QUEEN)
      } else {
        move
      }

    applyMoveToArray(boardArr, finalMove, pos.turn)

    var newCastling = pos.castlingRights
    if (movingPiece.type == PieceType.KING) {
      newCastling =
        if (pos.turn == PieceColor.WHITE) {
          newCastling and (CASTLE_WK or CASTLE_WQ).inv()
        } else {
          newCastling and (CASTLE_BK or CASTLE_BQ).inv()
        }
    }
    if (move.from == 0 || move.to == 0) newCastling = newCastling and CASTLE_WQ.inv()
    if (move.from == 7 || move.to == 7) newCastling = newCastling and CASTLE_WK.inv()
    if (move.from == 56 || move.to == 56) newCastling = newCastling and CASTLE_BQ.inv()
    if (move.from == 63 || move.to == 63) newCastling = newCastling and CASTLE_BK.inv()

    val newEp =
      if (movingPiece.type == PieceType.PAWN && abs(move.to / 8 - move.from / 8) == 2) {
        (move.from + move.to) / 2
      } else {
        -1
      }

    val newHalfmove =
      if (movingPiece.type == PieceType.PAWN || captured != null || finalMove.isEnPassant) {
        0
      } else {
        pos.halfmoveClock + 1
      }

    val nextTurn = pos.turn.opponent()
    val newFullmove =
      if (pos.turn == PieceColor.BLACK) pos.fullmoveNumber + 1 else pos.fullmoveNumber

    val nextPos =
      ChessPosition(
        board = boardArr.toList(),
        turn = nextTurn,
        castlingRights = newCastling,
        enPassantSquare = newEp,
        halfmoveClock = newHalfmove,
        fullmoveNumber = newFullmove,
        lastMove = finalMove,
      )
    return nextPos.copy(status = computeStatus(nextPos))
  }

  private fun computeStatus(pos: ChessPosition): GameStatus {
    val boardArr = pos.board.toTypedArray()
    val inCheck = isInCheck(boardArr, pos.turn)
    val hasLegalMove = generateLegalMoves(pos).isNotEmpty()
    return when {
      !hasLegalMove && inCheck -> GameStatus.CHECKMATE
      !hasLegalMove -> GameStatus.STALEMATE
      inCheck -> GameStatus.CHECK
      else -> GameStatus.PLAYING
    }
  }

  private fun applyMoveToArray(board: Array<Piece?>, move: ChessMove, turn: PieceColor) {
    val piece = board[move.from] ?: return
    board[move.from] = null

    if (move.isEnPassant) {
      val captureRank = if (turn == PieceColor.WHITE) (move.to / 8) - 1 else (move.to / 8) + 1
      val captureSq = captureRank * 8 + (move.to % 8)
      board[captureSq] = null
    }

    if (move.isCastleKingside) {
      val rankBase = (move.from / 8) * 8
      board[rankBase + 5] = board[rankBase + 7]
      board[rankBase + 7] = null
    } else if (move.isCastleQueenside) {
      val rankBase = (move.from / 8) * 8
      board[rankBase + 3] = board[rankBase]
      board[rankBase] = null
    }

    board[move.to] =
      if (move.promotion != null) {
        Piece(piece.color, move.promotion)
      } else {
        piece
      }
  }

  private fun generatePseudoLegalMoves(
    board: Array<Piece?>,
    turn: PieceColor,
    castlingRights: Int,
    enPassantSquare: Int,
  ): List<ChessMove> {
    val moves = ArrayList<ChessMove>(40)
    val forward = if (turn == PieceColor.WHITE) 1 else -1
    val startRank = if (turn == PieceColor.WHITE) 1 else 6
    val promoRank = if (turn == PieceColor.WHITE) 7 else 0

    for (sq in 0..63) {
      val piece = board[sq] ?: continue
      if (piece.color != turn) continue
      val file = sq % 8
      val rank = sq / 8

      when (piece.type) {
        PieceType.PAWN -> {
          val oneRank = rank + forward
          if (oneRank in 0..7) {
            val oneSq = oneRank * 8 + file
            if (board[oneSq] == null) {
              if (oneRank == promoRank) {
                moves.add(ChessMove(sq, oneSq, promotion = PieceType.QUEEN))
              } else {
                moves.add(ChessMove(sq, oneSq))
                if (rank == startRank) {
                  val twoSq = (rank + forward * 2) * 8 + file
                  if (board[twoSq] == null) {
                    moves.add(ChessMove(sq, twoSq))
                  }
                }
              }
            }
            for (df in intArrayOf(-1, 1)) {
              val cf = file + df
              if (cf in 0..7) {
                val capSq = oneRank * 8 + cf
                val target = board[capSq]
                if (target != null && target.color != turn) {
                  if (oneRank == promoRank) {
                    moves.add(ChessMove(sq, capSq, promotion = PieceType.QUEEN))
                  } else {
                    moves.add(ChessMove(sq, capSq))
                  }
                } else if (capSq == enPassantSquare) {
                  moves.add(ChessMove(sq, capSq, isEnPassant = true))
                }
              }
            }
          }
        }
        PieceType.KNIGHT -> {
          for (d in KNIGHT_OFFSETS) {
            val nf = file + d[0]
            val nr = rank + d[1]
            if (nf in 0..7 && nr in 0..7) {
              val to = nr * 8 + nf
              val target = board[to]
              if (target == null || target.color != turn) {
                moves.add(ChessMove(sq, to))
              }
            }
          }
        }
        PieceType.BISHOP -> addSlidingMoves(board, sq, turn, BISHOP_DIRS, moves)
        PieceType.ROOK -> addSlidingMoves(board, sq, turn, ROOK_DIRS, moves)
        PieceType.QUEEN -> {
          addSlidingMoves(board, sq, turn, BISHOP_DIRS, moves)
          addSlidingMoves(board, sq, turn, ROOK_DIRS, moves)
        }
        PieceType.KING -> {
          for (d in KING_OFFSETS) {
            val kf = file + d[0]
            val kr = rank + d[1]
            if (kf in 0..7 && kr in 0..7) {
              val to = kr * 8 + kf
              val target = board[to]
              if (target == null || target.color != turn) {
                moves.add(ChessMove(sq, to))
              }
            }
          }
          // Castling
          val opp = turn.opponent()
          if (turn == PieceColor.WHITE && sq == 4 && !isSquareAttacked(board, 4, opp)) {
            if (
              (castlingRights and CASTLE_WK) != 0 &&
                board[5] == null &&
                board[6] == null &&
                board[7]?.let { it.color == PieceColor.WHITE && it.type == PieceType.ROOK } ==
                  true &&
                !isSquareAttacked(board, 5, opp) &&
                !isSquareAttacked(board, 6, opp)
            ) {
              moves.add(ChessMove(4, 6, isCastleKingside = true))
            }
            if (
              (castlingRights and CASTLE_WQ) != 0 &&
                board[3] == null &&
                board[2] == null &&
                board[1] == null &&
                board[0]?.let { it.color == PieceColor.WHITE && it.type == PieceType.ROOK } ==
                  true &&
                !isSquareAttacked(board, 3, opp) &&
                !isSquareAttacked(board, 2, opp)
            ) {
              moves.add(ChessMove(4, 2, isCastleQueenside = true))
            }
          } else if (turn == PieceColor.BLACK && sq == 60 && !isSquareAttacked(board, 60, opp)) {
            if (
              (castlingRights and CASTLE_BK) != 0 &&
                board[61] == null &&
                board[62] == null &&
                board[63]?.let { it.color == PieceColor.BLACK && it.type == PieceType.ROOK } ==
                  true &&
                !isSquareAttacked(board, 61, opp) &&
                !isSquareAttacked(board, 62, opp)
            ) {
              moves.add(ChessMove(60, 62, isCastleKingside = true))
            }
            if (
              (castlingRights and CASTLE_BQ) != 0 &&
                board[59] == null &&
                board[58] == null &&
                board[57] == null &&
                board[56]?.let { it.color == PieceColor.BLACK && it.type == PieceType.ROOK } ==
                  true &&
                !isSquareAttacked(board, 59, opp) &&
                !isSquareAttacked(board, 58, opp)
            ) {
              moves.add(ChessMove(60, 58, isCastleQueenside = true))
            }
          }
        }
      }
    }
    return moves
  }

  private fun addSlidingMoves(
    board: Array<Piece?>,
    from: Int,
    turn: PieceColor,
    dirs: Array<IntArray>,
    out: MutableList<ChessMove>,
  ) {
    val file = from % 8
    val rank = from / 8
    for (d in dirs) {
      var cf = file + d[0]
      var cr = rank + d[1]
      while (cf in 0..7 && cr in 0..7) {
        val to = cr * 8 + cf
        val target = board[to]
        if (target == null) {
          out.add(ChessMove(from, to))
        } else {
          if (target.color != turn) out.add(ChessMove(from, to))
          break
        }
        cf += d[0]
        cr += d[1]
      }
    }
  }

  fun generateTip(pos: ChessPosition, move: ChessMove, nextPos: ChessPosition): String {
    val moving = pos.board[move.from] ?: return "Improves position"
    val captured = pos.board[move.to]

    if (nextPos.status == GameStatus.CHECKMATE) return "Delivers checkmate"
    if (move.isCastleKingside || move.isCastleQueenside) return "Castles king safely"
    if (move.promotion != null) return "Promotes pawn to queen"
    if (nextPos.status == GameStatus.CHECK) {
      return if (captured != null) "Captures ${captured.type.displayName} with check" else "Gives check"
    }
    if (move.isEnPassant) return "Captures pawn en passant"
    if (captured != null) return "Captures ${captured.type.displayName}"

    val toFile = move.to % 8
    val toRank = move.to / 8
    val fromRank = move.from / 8
    val isCenter = toFile in 2..5 && toRank in 2..5
    val isSweetCenter = toFile in 3..4 && toRank in 3..4

    if (moving.type == PieceType.KNIGHT || moving.type == PieceType.BISHOP) {
      val backRank = if (moving.color == PieceColor.WHITE) 0 else 7
      if (fromRank == backRank) return "Develops ${moving.type.displayName}"
    }
    if (moving.type == PieceType.ROOK && (toFile == 3 || toFile == 4)) {
      return "Activates rook on central file"
    }
    if (isSweetCenter || (moving.type == PieceType.PAWN && isCenter)) {
      return "Controls center"
    }
    if (moving.type == PieceType.PAWN) {
      val advanced = if (moving.color == PieceColor.WHITE) toRank >= 5 else toRank <= 2
      return if (advanced) "Pushes passed pawn" else "Gains space"
    }
    return "Improves piece activity"
  }

  private fun pieceFromFenChar(ch: Char): Piece? {
    val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
    val type =
      when (ch.lowercaseChar()) {
        'p' -> PieceType.PAWN
        'n' -> PieceType.KNIGHT
        'b' -> PieceType.BISHOP
        'r' -> PieceType.ROOK
        'q' -> PieceType.QUEEN
        'k' -> PieceType.KING
        else -> return null
      }
    return Piece(color, type)
  }
}
