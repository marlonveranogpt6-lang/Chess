package com.example.chess

import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.isActive

data class EngineResult(val move: ChessMove, val scoreCp: Int)

class ChessEngine {
  companion object {
    private const val INF = 1_000_000
    private const val MATE_SCORE = 900_000
    private const val MAX_PLY = 64
    private const val TT_SIZE = 1 shl 16
    private const val TT_MASK = TT_SIZE - 1

    private const val TT_EXACT = 0
    private const val TT_LOWER = 1
    private const val TT_UPPER = 2

    private const val EMPTY = 0
    private const val WP = 1
    private const val WN = 2
    private const val WB = 3
    private const val WR = 4
    private const val WQ = 5
    private const val WK = 6

    private val PIECE_VALUES = intArrayOf(0, 100, 320, 330, 500, 900, 20000)

    // Indexed by rank (0=rank 1, 7=rank 8) * 8 + file (0=a..7=h) for White
    private val PAWN_PST =
      intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        5, 10, 10, -20, -20, 10, 10, 5,
        5, -5, -10, 0, 0, -10, -5, 5,
        0, 0, 0, 24, 24, 0, 0, 0,
        5, 5, 12, 28, 28, 12, 5, 5,
        12, 12, 22, 32, 32, 22, 12, 12,
        50, 50, 50, 50, 50, 50, 50, 50,
        0, 0, 0, 0, 0, 0, 0, 0,
      )

    private val KNIGHT_PST =
      intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -30, 5, 12, 16, 16, 12, 5, -30,
        -30, 0, 16, 22, 22, 16, 0, -30,
        -30, 5, 16, 22, 22, 16, 5, -30,
        -30, 0, 12, 16, 16, 12, 0, -30,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50,
      )

    private val BISHOP_PST =
      intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 6, 0, 0, 0, 0, 6, -10,
        -10, 10, 10, 12, 12, 10, 10, -10,
        -10, 0, 12, 14, 14, 12, 0, -10,
        -10, 6, 6, 14, 14, 6, 6, -10,
        -10, 0, 6, 10, 10, 6, 0, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -10, -10, -10, -10, -20,
      )

    private val ROOK_PST =
      intArrayOf(
        0, 0, 4, 8, 8, 4, 0, 0,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        5, 12, 12, 12, 12, 12, 12, 5,
        0, 0, 0, 0, 0, 0, 0, 0,
      )

    private val QUEEN_PST =
      intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -10, 5, 5, 5, 5, 5, 0, -10,
        0, 0, 5, 5, 5, 5, 0, -5,
        -5, 0, 5, 5, 5, 5, 0, -5,
        -10, 0, 5, 5, 5, 5, 0, -10,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20,
      )

    private val KING_MID_PST =
      intArrayOf(
        20, 30, 10, 0, 0, 10, 30, 20,
        20, 20, 0, 0, 0, 0, 20, 20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
      )

    private val KNIGHT_STEPS = arrayOf(intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2), intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2))
    private val KING_STEPS = arrayOf(intArrayOf(1, 0), intArrayOf(1, 1), intArrayOf(0, 1), intArrayOf(-1, 1), intArrayOf(-1, 0), intArrayOf(-1, -1), intArrayOf(0, -1), intArrayOf(1, -1))
    private val BISHOP_DIRS = arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))
    private val ROOK_DIRS = arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))

    // Compact classic opening book keyed by FEN board+turn+castling+ep
    private val OPENING_BOOK =
      mapOf(
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -" to "e2e4",
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3" to "c7c5",
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq d3" to "d7d5",
        "rnbqkbnr/pppppppp/8/8/2P5/8/PP1PPPPP/RNBQKBNR b KQkq c3" to "e7e5",
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6" to "g1f3",
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6" to "g1f3",
        "rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to "d2d4",
        "rnbqkbnr/pp1ppppp/2p5/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq -" to "d2d4",
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq d6" to "c2c4",
        "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to "f1b5",
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to "b8c6",
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq -" to "d7d6",
        "rnbqkbnr/pp2pppp/3p4/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq -" to "d2d4",
        "rnbqkbnr/ppp1pppp/8/3p4/2PP4/8/PP2PPPP/RNBQKBNR b KQkq c3" to "e7e6",
      )

    // Deterministic Zobrist keys
    private val ZOBRIST_PIECES = Array(13) { LongArray(64) }
    private val ZOBRIST_CASTLING = LongArray(16)
    private val ZOBRIST_EP = LongArray(8)
    private val ZOBRIST_BLACK_TURN: Long

    init {
      var seed = 0x9E3779B97F4A7C15UL.toLong()
      fun nextRand(): Long {
        seed = seed xor (seed ushr 12)
        seed = seed xor (seed shl 25)
        seed = seed xor (seed ushr 27)
        return seed * 0x2545F4914F6CDD1DL
      }
      for (p in 0..12) {
        for (sq in 0..63) ZOBRIST_PIECES[p][sq] = nextRand()
      }
      for (i in 0..15) ZOBRIST_CASTLING[i] = nextRand()
      for (i in 0..7) ZOBRIST_EP[i] = nextRand()
      ZOBRIST_BLACK_TURN = nextRand()
    }
  }

  private val ttKeys = LongArray(TT_SIZE)
  private val ttDepth = IntArray(TT_SIZE)
  private val ttFlags = IntArray(TT_SIZE)
  private val ttScores = IntArray(TT_SIZE)
  private val ttMoves = IntArray(TT_SIZE)

  private val killer1 = IntArray(MAX_PLY)
  private val killer2 = IntArray(MAX_PLY)
  private val history = Array(13) { IntArray(64) }

  private var nodes = 0
  private var deadlineMs = 0L
  private var aborted = false

  suspend fun findBestMove(pos: ChessPosition, strength: EngineStrength): EngineResult? {
    val legalMoves = ChessRules.generateLegalMoves(pos)
    if (legalMoves.isEmpty()) return null
    if (legalMoves.size == 1) return EngineResult(legalMoves[0], 0)

    // Opening book shortcut for Medium/Strong
    if (strength != EngineStrength.EASY) {
      val bookKey = ChessRules.toFen(pos, includeCounters = false)
      val uci = OPENING_BOOK[bookKey]
      if (uci != null && uci.length == 4) {
        val from = parseSquareName(uci.substring(0, 2))
        val to = parseSquareName(uci.substring(2, 4))
        val match = legalMoves.firstOrNull { it.from == from && it.to == to }
        if (match != null) return EngineResult(match, 25)
      }
    }

    // Search setup
    val board = IntArray(64)
    for (i in 0..63) {
      val p = pos.board[i]
      board[i] =
        if (p == null) {
          EMPTY
        } else {
          val code = p.type.ordinal + 1
          if (p.color == PieceColor.WHITE) code else -code
        }
    }

    val sideToMove = if (pos.turn == PieceColor.WHITE) 1 else -1
    var castling = pos.castlingRights
    var ep = pos.enPassantSquare
    val hash = computeHash(board, sideToMove, castling, ep)

    killer1.fill(0)
    killer2.fill(0)
    for (arr in history) arr.fill(0)

    nodes = 0
    aborted = false
    val startMs = System.currentTimeMillis()
    deadlineMs = startMs + strength.timeBudgetMs

    var bestMoveCode = encodeMove(legalMoves[0])
    var bestScore = 0

    for (depth in 1..strength.maxDepth) {
      if (!coroutineContext.isActive) break
      val score = negamax(board, sideToMove, castling, ep, hash, depth, 0, -INF, INF, allowNull = true)
      if (aborted) break

      val idx = (hash and TT_MASK.toLong()).toInt()
      if (ttKeys[idx] == hash && ttMoves[idx] != 0) {
        bestMoveCode = ttMoves[idx]
      }
      bestScore = score
      if (abs(score) >= MATE_SCORE - 100) break
      if (System.currentTimeMillis() - startMs > strength.timeBudgetMs * 7 / 10) break
    }

    val from = bestMoveCode and 0x3F
    val to = (bestMoveCode ushr 6) and 0x3F
    val promoCode = (bestMoveCode ushr 12) and 0x7
    val chosen =
      legalMoves.firstOrNull {
        it.from == from && it.to == to && (promoCode == 0 || it.promotion?.ordinal?.plus(1) == promoCode)
      } ?: legalMoves[0]

    return EngineResult(chosen, bestScore)
  }

  private fun negamax(
    board: IntArray,
    side: Int,
    castling: Int,
    ep: Int,
    hash: Long,
    depth: Int,
    ply: Int,
    alphaInit: Int,
    beta: Int,
    allowNull: Boolean,
  ): Int {
    if ((++nodes and 2047) == 0 && System.currentTimeMillis() >= deadlineMs) {
      aborted = true
      return 0
    }
    if (ply >= MAX_PLY - 1) return evaluate(board, side)

    val inCheck = isSideInCheck(board, side)
    val effectiveDepth = if (inCheck && depth < MAX_PLY - 2) depth + 1 else depth

    if (effectiveDepth <= 0) {
      return quiescence(board, side, castling, ep, ply, alphaInit, beta)
    }

    var alpha = alphaInit
    val origAlpha = alphaInit

    val ttIdx = (hash and TT_MASK.toLong()).toInt()
    var ttMove = 0
    if (ttKeys[ttIdx] == hash) {
      ttMove = ttMoves[ttIdx]
      if (ttDepth[ttIdx] >= effectiveDepth && ply > 0) {
        val ttScore = ttScores[ttIdx]
        when (ttFlags[ttIdx]) {
          TT_EXACT -> return ttScore
          TT_LOWER -> if (ttScore >= beta) return ttScore else alpha = max(alpha, ttScore)
          TT_UPPER -> if (ttScore <= alpha) return ttScore else {}
        }
        if (alpha >= beta) return ttScore
      }
    }

    // Null-move pruning
    if (allowNull && !inCheck && effectiveDepth >= 3 && ply > 0 && hasNonPawnMaterial(board, side)) {
      val nextHash = hash xor ZOBRIST_BLACK_TURN xor (if (ep != -1) ZOBRIST_EP[ep % 8] else 0L)
      val nullScore = -negamax(board, -side, castling, -1, nextHash, effectiveDepth - 3, ply + 1, -beta, -beta + 1, false)
      if (aborted) return 0
      if (nullScore >= beta) return beta
    }

    val moves = IntArray(218)
    val scores = IntArray(218)
    val count = generateMoves(board, side, castling, ep, moves, capturesOnly = false)

    for (i in 0 until count) {
      val m = moves[i]
      scores[i] = scoreMove(board, m, ttMove, ply)
    }

    var legalCount = 0
    var bestScore = -INF
    var bestMove = 0

    for (i in 0 until count) {
      pickNextMove(moves, scores, i, count)
      val move = moves[i]

      val from = move and 0x3F
      val to = (move ushr 6) and 0x3F
      val promo = (move ushr 12) and 0x7
      val flags = (move ushr 15) and 0x7

      val movedPiece = board[from]
      val capturedPiece = board[to]

      // Make move
      board[from] = EMPTY
      var epCapSq = -1
      var epCapPiece = EMPTY
      if (flags == 1) { // En passant
        val capRank = if (side == 1) (to / 8) - 1 else (to / 8) + 1
        epCapSq = capRank * 8 + (to % 8)
        epCapPiece = board[epCapSq]
        board[epCapSq] = EMPTY
      } else if (flags == 2) { // Castle K
        val base = (from / 8) * 8
        board[base + 5] = board[base + 7]
        board[base + 7] = EMPTY
      } else if (flags == 3) { // Castle Q
        val base = (from / 8) * 8
        board[base + 3] = board[base]
        board[base] = EMPTY
      }
      board[to] = if (promo != 0) promo * side else movedPiece

      if (isSideInCheck(board, side)) {
        // Undo move
        undoRawMove(board, from, to, movedPiece, capturedPiece, flags, epCapSq, epCapPiece)
        continue
      }

      legalCount++
      val nextCastling = updateCastling(castling, from, to, movedPiece)
      val nextEp =
        if (abs(movedPiece) == WP && abs(to / 8 - from / 8) == 2) (from + to) / 2 else -1
      val nextHash = computeHash(board, -side, nextCastling, nextEp)

      val score =
        -negamax(board, -side, nextCastling, nextEp, nextHash, effectiveDepth - 1, ply + 1, -beta, -alpha, true)

      undoRawMove(board, from, to, movedPiece, capturedPiece, flags, epCapSq, epCapPiece)
      if (aborted) return 0

      if (score > bestScore) {
        bestScore = score
        bestMove = move
      }
      if (score > alpha) {
        alpha = score
        if (alpha >= beta) {
          if (capturedPiece == EMPTY && flags != 1) {
            if (killer1[ply] != move) {
              killer2[ply] = killer1[ply]
              killer1[ply] = move
            }
            val pIdx = movedPiece + 6
            history[pIdx][to] = min(history[pIdx][to] + effectiveDepth * effectiveDepth, 50_000)
          }
          break
        }
      }
    }

    if (legalCount == 0) {
      return if (inCheck) -MATE_SCORE + ply else 0
    }

    val flag =
      when {
        bestScore <= origAlpha -> TT_UPPER
        bestScore >= beta -> TT_LOWER
        else -> TT_EXACT
      }
    ttKeys[ttIdx] = hash
    ttDepth[ttIdx] = effectiveDepth
    ttFlags[ttIdx] = flag
    ttScores[ttIdx] = bestScore
    if (bestMove != 0) ttMoves[ttIdx] = bestMove

    return bestScore
  }

  private fun quiescence(
    board: IntArray,
    side: Int,
    castling: Int,
    ep: Int,
    ply: Int,
    alphaInit: Int,
    beta: Int,
  ): Int {
    if ((++nodes and 2047) == 0 && System.currentTimeMillis() >= deadlineMs) {
      aborted = true
      return 0
    }
    val standPat = evaluate(board, side)
    if (ply >= MAX_PLY - 1) return standPat
    if (standPat >= beta) return beta
    var alpha = max(alphaInit, standPat)

    val moves = IntArray(128)
    val scores = IntArray(128)
    val count = generateMoves(board, side, castling, ep, moves, capturesOnly = true)

    for (i in 0 until count) {
      scores[i] = scoreMove(board, moves[i], 0, ply)
    }

    for (i in 0 until count) {
      pickNextMove(moves, scores, i, count)
      val move = moves[i]
      val from = move and 0x3F
      val to = (move ushr 6) and 0x3F
      val promo = (move ushr 12) and 0x7
      val flags = (move ushr 15) and 0x7

      val movedPiece = board[from]
      val capturedPiece = board[to]

      // Delta pruning
      val gain = PIECE_VALUES[abs(capturedPiece)] + if (promo != 0) 800 else 0
      if (standPat + gain + 200 < alpha) continue

      board[from] = EMPTY
      var epCapSq = -1
      var epCapPiece = EMPTY
      if (flags == 1) {
        val capRank = if (side == 1) (to / 8) - 1 else (to / 8) + 1
        epCapSq = capRank * 8 + (to % 8)
        epCapPiece = board[epCapSq]
        board[epCapSq] = EMPTY
      }
      board[to] = if (promo != 0) promo * side else movedPiece

      if (isSideInCheck(board, side)) {
        undoRawMove(board, from, to, movedPiece, capturedPiece, flags, epCapSq, epCapPiece)
        continue
      }

      val score = -quiescence(board, -side, castling, -1, ply + 1, -beta, -alpha)
      undoRawMove(board, from, to, movedPiece, capturedPiece, flags, epCapSq, epCapPiece)
      if (aborted) return 0

      if (score >= beta) return beta
      if (score > alpha) alpha = score
    }
    return alpha
  }

  private fun evaluate(board: IntArray, side: Int): Int {
    var score = 0
    var whiteBishops = 0
    var blackBishops = 0

    for (sq in 0..63) {
      val p = board[sq]
      if (p == EMPTY) continue
      val isWhite = p > 0
      val type = abs(p)
      val pstSq = if (isWhite) sq else ((7 - sq / 8) * 8 + (sq % 8))

      val material = PIECE_VALUES[type]
      val pst =
        when (type) {
          WP -> PAWN_PST[pstSq]
          WN -> KNIGHT_PST[pstSq]
          WB -> {
            if (isWhite) whiteBishops++ else blackBishops++
            BISHOP_PST[pstSq]
          }
          WR -> ROOK_PST[pstSq]
          WQ -> QUEEN_PST[pstSq]
          WK -> KING_MID_PST[pstSq]
          else -> 0
        }

      if (isWhite) score += material + pst else score -= (material + pst)
    }

    if (whiteBishops >= 2) score += 30
    if (blackBishops >= 2) score -= 30

    return score * side
  }

  private fun hasNonPawnMaterial(board: IntArray, side: Int): Boolean {
    for (sq in 0..63) {
      val p = board[sq]
      if (p * side > 0) {
        val type = abs(p)
        if (type in WN..WQ) return true
      }
    }
    return false
  }

  private fun undoRawMove(
    board: IntArray,
    from: Int,
    to: Int,
    movedPiece: Int,
    capturedPiece: Int,
    flags: Int,
    epCapSq: Int,
    epCapPiece: Int,
  ) {
    board[from] = movedPiece
    board[to] = capturedPiece
    if (flags == 1 && epCapSq != -1) {
      board[epCapSq] = epCapPiece
    } else if (flags == 2) {
      val base = (from / 8) * 8
      board[base + 7] = board[base + 5]
      board[base + 5] = EMPTY
    } else if (flags == 3) {
      val base = (from / 8) * 8
      board[base] = board[base + 3]
      board[base + 3] = EMPTY
    }
  }

  private fun updateCastling(castling: Int, from: Int, to: Int, movedPiece: Int): Int {
    var c = castling
    if (movedPiece == WK) c = c and (ChessRules.CASTLE_WK or ChessRules.CASTLE_WQ).inv()
    if (movedPiece == -WK) c = c and (ChessRules.CASTLE_BK or ChessRules.CASTLE_BQ).inv()
    if (from == 0 || to == 0) c = c and ChessRules.CASTLE_WQ.inv()
    if (from == 7 || to == 7) c = c and ChessRules.CASTLE_WK.inv()
    if (from == 56 || to == 56) c = c and ChessRules.CASTLE_BQ.inv()
    if (from == 63 || to == 63) c = c and ChessRules.CASTLE_BK.inv()
    return c
  }

  private fun scoreMove(board: IntArray, move: Int, ttMove: Int, ply: Int): Int {
    if (move == ttMove) return 2_000_000
    val from = move and 0x3F
    val to = (move ushr 6) and 0x3F
    val promo = (move ushr 12) and 0x7
    val flags = (move ushr 15) and 0x7
    val captured = board[to]
    if (captured != EMPTY || flags == 1) {
      val victim = if (flags == 1) WP else abs(captured)
      val attacker = abs(board[from])
      return 1_000_000 + PIECE_VALUES[victim] * 10 - PIECE_VALUES[attacker]
    }
    if (promo != 0) return 900_000 + PIECE_VALUES[promo]
    if (killer1[ply] == move) return 800_000
    if (killer2[ply] == move) return 700_000
    return history[board[from] + 6][to]
  }

  private fun pickNextMove(moves: IntArray, scores: IntArray, idx: Int, count: Int) {
    var bestIdx = idx
    var bestScore = scores[idx]
    for (j in idx + 1 until count) {
      if (scores[j] > bestScore) {
        bestScore = scores[j]
        bestIdx = j
      }
    }
    if (bestIdx != idx) {
      val tm = moves[idx]
      moves[idx] = moves[bestIdx]
      moves[bestIdx] = tm
      val ts = scores[idx]
      scores[idx] = scores[bestIdx]
      scores[bestIdx] = ts
    }
  }

  private fun isSideInCheck(board: IntArray, side: Int): Boolean {
    val kingPiece = WK * side
    var kingSq = -1
    for (i in 0..63) {
      if (board[i] == kingPiece) {
        kingSq = i
        break
      }
    }
    if (kingSq == -1) return false
    return isSquareAttacked(board, kingSq, -side)
  }

  private fun isSquareAttacked(board: IntArray, sq: Int, bySide: Int): Boolean {
    val file = sq % 8
    val rank = sq / 8

    val pawn = WP * bySide
    val pawnRank = if (bySide == 1) rank - 1 else rank + 1
    if (pawnRank in 0..7) {
      if (file > 0 && board[pawnRank * 8 + file - 1] == pawn) return true
      if (file < 7 && board[pawnRank * 8 + file + 1] == pawn) return true
    }

    val knight = WN * bySide
    for (d in KNIGHT_STEPS) {
      val nf = file + d[0]
      val nr = rank + d[1]
      if (nf in 0..7 && nr in 0..7 && board[nr * 8 + nf] == knight) return true
    }

    val king = WK * bySide
    for (d in KING_STEPS) {
      val kf = file + d[0]
      val kr = rank + d[1]
      if (kf in 0..7 && kr in 0..7 && board[kr * 8 + kf] == king) return true
    }

    val bishop = WB * bySide
    val queen = WQ * bySide
    for (d in BISHOP_DIRS) {
      var cf = file + d[0]
      var cr = rank + d[1]
      while (cf in 0..7 && cr in 0..7) {
        val p = board[cr * 8 + cf]
        if (p != EMPTY) {
          if (p == bishop || p == queen) return true
          break
        }
        cf += d[0]
        cr += d[1]
      }
    }

    val rook = WR * bySide
    for (d in ROOK_DIRS) {
      var cf = file + d[0]
      var cr = rank + d[1]
      while (cf in 0..7 && cr in 0..7) {
        val p = board[cr * 8 + cf]
        if (p != EMPTY) {
          if (p == rook || p == queen) return true
          break
        }
        cf += d[0]
        cr += d[1]
      }
    }
    return false
  }

  private fun generateMoves(
    board: IntArray,
    side: Int,
    castling: Int,
    ep: Int,
    out: IntArray,
    capturesOnly: Boolean,
  ): Int {
    var count = 0
    val forward = if (side == 1) 1 else -1
    val startRank = if (side == 1) 1 else 6
    val promoRank = if (side == 1) 7 else 0

    for (sq in 0..63) {
      val p = board[sq]
      if (p * side <= 0) continue
      val type = abs(p)
      val file = sq % 8
      val rank = sq / 8

      when (type) {
        WP -> {
          val oneRank = rank + forward
          if (oneRank in 0..7) {
            val oneSq = oneRank * 8 + file
            if (!capturesOnly && board[oneSq] == EMPTY) {
              if (oneRank == promoRank) {
                out[count++] = encodeRaw(sq, oneSq, WQ, 0)
              } else {
                out[count++] = encodeRaw(sq, oneSq, 0, 0)
                if (rank == startRank) {
                  val twoSq = (rank + forward * 2) * 8 + file
                  if (board[twoSq] == EMPTY) {
                    out[count++] = encodeRaw(sq, twoSq, 0, 0)
                  }
                }
              }
            }
            for (df in intArrayOf(-1, 1)) {
              val cf = file + df
              if (cf in 0..7) {
                val capSq = oneRank * 8 + cf
                val target = board[capSq]
                if (target * side < 0) {
                  if (oneRank == promoRank) {
                    out[count++] = encodeRaw(sq, capSq, WQ, 0)
                  } else {
                    out[count++] = encodeRaw(sq, capSq, 0, 0)
                  }
                } else if (capSq == ep) {
                  out[count++] = encodeRaw(sq, capSq, 0, 1)
                }
              }
            }
          }
        }
        WN -> {
          for (d in KNIGHT_STEPS) {
            val nf = file + d[0]
            val nr = rank + d[1]
            if (nf in 0..7 && nr in 0..7) {
              val to = nr * 8 + nf
              val target = board[to]
              if (target * side < 0 || (!capturesOnly && target == EMPTY)) {
                out[count++] = encodeRaw(sq, to, 0, 0)
              }
            }
          }
        }
        WB -> count = addRayMoves(board, sq, side, BISHOP_DIRS, out, count, capturesOnly)
        WR -> count = addRayMoves(board, sq, side, ROOK_DIRS, out, count, capturesOnly)
        WQ -> {
          count = addRayMoves(board, sq, side, BISHOP_DIRS, out, count, capturesOnly)
          count = addRayMoves(board, sq, side, ROOK_DIRS, out, count, capturesOnly)
        }
        WK -> {
          for (d in KING_STEPS) {
            val kf = file + d[0]
            val kr = rank + d[1]
            if (kf in 0..7 && kr in 0..7) {
              val to = kr * 8 + kf
              val target = board[to]
              if (target * side < 0 || (!capturesOnly && target == EMPTY)) {
                out[count++] = encodeRaw(sq, to, 0, 0)
              }
            }
          }
          if (!capturesOnly) {
            if (side == 1 && sq == 4 && !isSquareAttacked(board, 4, -1)) {
              if ((castling and ChessRules.CASTLE_WK) != 0 && board[5] == EMPTY && board[6] == EMPTY && board[7] == WR && !isSquareAttacked(board, 5, -1) && !isSquareAttacked(board, 6, -1)) {
                out[count++] = encodeRaw(4, 6, 0, 2)
              }
              if ((castling and ChessRules.CASTLE_WQ) != 0 && board[3] == EMPTY && board[2] == EMPTY && board[1] == EMPTY && board[0] == WR && !isSquareAttacked(board, 3, -1) && !isSquareAttacked(board, 2, -1)) {
                out[count++] = encodeRaw(4, 2, 0, 3)
              }
            } else if (side == -1 && sq == 60 && !isSquareAttacked(board, 60, 1)) {
              if ((castling and ChessRules.CASTLE_BK) != 0 && board[61] == EMPTY && board[62] == EMPTY && board[63] == -WR && !isSquareAttacked(board, 61, 1) && !isSquareAttacked(board, 62, 1)) {
                out[count++] = encodeRaw(60, 62, 0, 2)
              }
              if ((castling and ChessRules.CASTLE_BQ) != 0 && board[59] == EMPTY && board[58] == EMPTY && board[57] == EMPTY && board[56] == -WR && !isSquareAttacked(board, 59, 1) && !isSquareAttacked(board, 58, 1)) {
                out[count++] = encodeRaw(60, 58, 0, 3)
              }
            }
          }
        }
      }
    }
    return count
  }

  private fun addRayMoves(
    board: IntArray,
    from: Int,
    side: Int,
    dirs: Array<IntArray>,
    out: IntArray,
    countInit: Int,
    capturesOnly: Boolean,
  ): Int {
    var count = countInit
    val file = from % 8
    val rank = from / 8
    for (d in dirs) {
      var cf = file + d[0]
      var cr = rank + d[1]
      while (cf in 0..7 && cr in 0..7) {
        val to = cr * 8 + cf
        val target = board[to]
        if (target == EMPTY) {
          if (!capturesOnly) out[count++] = encodeRaw(from, to, 0, 0)
        } else {
          if (target * side < 0) out[count++] = encodeRaw(from, to, 0, 0)
          break
        }
        cf += d[0]
        cr += d[1]
      }
    }
    return count
  }

  private fun computeHash(board: IntArray, side: Int, castling: Int, ep: Int): Long {
    var h = if (side == -1) ZOBRIST_BLACK_TURN else 0L
    for (sq in 0..63) {
      val p = board[sq]
      if (p != EMPTY) h = h xor ZOBRIST_PIECES[p + 6][sq]
    }
    h = h xor ZOBRIST_CASTLING[castling and 0xF]
    if (ep != -1) h = h xor ZOBRIST_EP[ep % 8]
    return h
  }

  private fun encodeRaw(from: Int, to: Int, promo: Int, flags: Int): Int =
    from or (to shl 6) or (promo shl 12) or (flags shl 15)

  private fun encodeMove(move: ChessMove): Int {
    val promo = move.promotion?.ordinal?.plus(1) ?: 0
    val flags =
      when {
        move.isEnPassant -> 1
        move.isCastleKingside -> 2
        move.isCastleQueenside -> 3
        else -> 0
      }
    return encodeRaw(move.from, move.to, promo, flags)
  }
}
