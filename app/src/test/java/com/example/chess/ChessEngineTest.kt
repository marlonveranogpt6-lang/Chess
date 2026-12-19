package com.example.chess

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

  @Test
  fun startingPositionHasTwentyLegalMoves() {
    val pos = ChessRules.initialPosition()
    val moves = ChessRules.generateLegalMoves(pos)
    assertEquals(20, moves.size)
  }

  @Test
  fun coordinateFormatIsAlwaysLowercaseSquareToSquare() {
    val move = ChessMove(from = parseSquareName("e2"), to = parseSquareName("e4"))
    assertEquals("e2 to e4", move.toCoordinateText())
  }

  @Test
  fun fenRoundTripAndEnPassantValidationWork() {
    val fen = "rnbqkbnr/ppp1pppp/8/3pP3/8/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 2"
    val pos = ChessRules.parseFen(fen)
    assertNotNull(pos)
    val epMoves = ChessRules.legalMovesFromSquare(pos!!, parseSquareName("e5"))
      .filter { it.isEnPassant }
    assertEquals(1, epMoves.size)
    assertEquals(parseSquareName("d6"), epMoves[0].to)

    val afterEp = ChessRules.applyMove(pos, epMoves[0])
    assertNull(afterEp.board[parseSquareName("d5")])
    assertEquals(Piece(PieceColor.WHITE, PieceType.PAWN), afterEp.board[parseSquareName("d6")])
  }

  @Test
  fun castlingMovesRookAndUpdatesRights() {
    val fen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"
    val pos = ChessRules.parseFen(fen)!!
    val castleMoves = ChessRules.legalMovesFromSquare(pos, parseSquareName("e1"))
      .filter { it.isCastleKingside || it.isCastleQueenside }
    assertEquals(2, castleMoves.size)

    val kingside = castleMoves.first { it.isCastleKingside }
    val next = ChessRules.applyMove(pos, kingside)
    assertEquals(Piece(PieceColor.WHITE, PieceType.KING), next.board[parseSquareName("g1")])
    assertEquals(Piece(PieceColor.WHITE, PieceType.ROOK), next.board[parseSquareName("f1")])
    assertNull(next.board[parseSquareName("h1")])
  }

  @Test
  fun pawnPromotionAutoPromotesToQueen() {
    val fen = "7k/P7/8/8/8/8/8/7K w - - 0 1"
    val pos = ChessRules.parseFen(fen)!!
    val promoMove = ChessRules.legalMovesFromSquare(pos, parseSquareName("a7"))
      .first { it.to == parseSquareName("a8") }
    val next = ChessRules.applyMove(pos, promoMove)
    assertEquals(Piece(PieceColor.WHITE, PieceType.QUEEN), next.board[parseSquareName("a8")])
  }

  @Test
  fun alphaBetaEngineFindsMateInOne() = runBlocking {
    // White Queen on h5 and Bishop on c4 -> Qxf7# is mate in 1
    val fen = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 3"
    val pos = ChessRules.parseFen(fen)!!
    val engine = ChessEngine()
    val result = engine.findBestMove(pos, EngineStrength.MEDIUM)
    assertNotNull(result)
    assertEquals("h5 to f7", result!!.move.toCoordinateText())

    val after = ChessRules.applyMove(pos, result.move)
    assertEquals(GameStatus.CHECKMATE, after.status)
    assertEquals("Delivers checkmate", ChessRules.generateTip(pos, result.move, after))
  }

  @Test
  fun invalidFenReturnsNull() {
    assertNull(ChessRules.parseFen("not a valid fen"))
    assertTrue(ChessRules.parseFen(ChessRules.STARTING_FEN) != null)
  }
}
