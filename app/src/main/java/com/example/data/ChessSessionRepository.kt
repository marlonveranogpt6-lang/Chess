package com.example.data

import android.content.Context
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.ChessRules
import com.example.chess.EngineAdvice
import com.example.chess.EngineStrength
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ChessUiState(
  val position: ChessPosition = ChessRules.initialPosition(),
  val history: List<ChessPosition> = emptyList(),
  val selectedSquare: Int? = null,
  val legalTargets: Set<Int> = emptySet(),
  val playerSide: PieceColor = PieceColor.WHITE,
  val isBoardFlipped: Boolean = false,
  val isBoardExpanded: Boolean = false,
  val isOverlayExpanded: Boolean = false,
  val isOverlayActive: Boolean = false,
  val strength: EngineStrength = EngineStrength.MEDIUM,
  val pillOpacity: Float = 0.94f,
  val showArrow: Boolean = true,
  val advice: EngineAdvice = EngineAdvice(isThinking = true),
  val fenError: String? = null,
)

class ChessSessionRepository private constructor(context: Context) {
  private val appContext = context.applicationContext
  private val prefsRepo = PreferencesRepository(appContext)
  private val engine = ChessEngine()
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _state = MutableStateFlow(ChessUiState())
  val state: StateFlow<ChessUiState> = _state.asStateFlow()

  private var searchJob: Job? = null

  init {
    scope.launch {
      var initialized = false
      prefsRepo.prefsFlow.collect { prefs ->
        val sideChanged = _state.value.playerSide != prefs.playerSide
        val strengthChanged = _state.value.strength != prefs.strength
        _state.update {
          it.copy(
            pillOpacity = prefs.pillOpacity,
            strength = prefs.strength,
            showArrow = prefs.showArrow,
            playerSide = prefs.playerSide,
          )
        }
        if (!initialized || sideChanged || strengthChanged) {
          initialized = true
          recalculateIfPlayerTurn()
        }
      }
    }
  }

  fun toggleBoardExpanded() {
    _state.update { it.copy(isBoardExpanded = !it.isBoardExpanded, fenError = null) }
  }

  fun setBoardExpanded(expanded: Boolean) {
    _state.update { it.copy(isBoardExpanded = expanded, fenError = null) }
  }

  fun toggleOverlayExpanded() {
    _state.update { it.copy(isOverlayExpanded = !it.isOverlayExpanded, fenError = null) }
  }

  fun setOverlayActive(active: Boolean) {
    _state.update {
      it.copy(
        isOverlayActive = active,
        isOverlayExpanded = if (!active) false else it.isOverlayExpanded,
      )
    }
  }

  fun swapPlayerSide() {
    val nextSide = _state.value.playerSide.opponent()
    _state.update {
      it.copy(
        playerSide = nextSide,
        isBoardFlipped = nextSide == PieceColor.BLACK,
        selectedSquare = null,
        legalTargets = emptySet(),
      )
    }
    scope.launch { prefsRepo.setPlayerSide(nextSide) }
    recalculateIfPlayerTurn()
  }

  fun flipBoard() {
    _state.update { it.copy(isBoardFlipped = !it.isBoardFlipped) }
  }

  fun setStrength(strength: EngineStrength) {
    _state.update { it.copy(strength = strength) }
    scope.launch { prefsRepo.setStrength(strength) }
    recalculateIfPlayerTurn()
  }

  fun setPillOpacity(opacity: Float) {
    val clamped = opacity.coerceIn(0.30f, 1.0f)
    _state.update { it.copy(pillOpacity = clamped) }
    scope.launch { prefsRepo.setPillOpacity(clamped) }
  }

  fun setShowArrow(show: Boolean) {
    _state.update { it.copy(showArrow = show) }
    scope.launch { prefsRepo.setShowArrow(show) }
  }

  fun onSquareTapped(square: Int) {
    val current = _state.value
    val pos = current.position
    if (pos.status == GameStatus.CHECKMATE || pos.status == GameStatus.STALEMATE) return

    val selected = current.selectedSquare
    if (selected != null && square in current.legalTargets) {
      val legalMove =
        ChessRules.legalMovesFromSquare(pos, selected).firstOrNull { it.to == square }
      if (legalMove != null) {
        playMove(legalMove)
        return
      }
    }

    val tappedPiece = pos.board.getOrNull(square)
    if (tappedPiece != null && tappedPiece.color == pos.turn) {
      if (selected == square) {
        _state.update { it.copy(selectedSquare = null, legalTargets = emptySet()) }
      } else {
        val moves = ChessRules.legalMovesFromSquare(pos, square)
        _state.update {
          it.copy(
            selectedSquare = square,
            legalTargets = moves.map { m -> m.to }.toSet(),
            fenError = null,
          )
        }
      }
    } else {
      _state.update { it.copy(selectedSquare = null, legalTargets = emptySet()) }
    }
  }

  private fun playMove(move: ChessMove) {
    val current = _state.value
    val nextPos = ChessRules.applyMove(current.position, move)
    _state.update {
      it.copy(
        position = nextPos,
        history = current.history + current.position,
        selectedSquare = null,
        legalTargets = emptySet(),
        fenError = null,
      )
    }
    recalculateIfPlayerTurn()
  }

  fun undoMove() {
    val current = _state.value
    if (current.history.isEmpty()) return
    val prevPos = current.history.last()
    _state.update {
      it.copy(
        position = prevPos,
        history = current.history.dropLast(1),
        selectedSquare = null,
        legalTargets = emptySet(),
        fenError = null,
      )
    }
    recalculateIfPlayerTurn()
  }

  fun newGame() {
    _state.update {
      it.copy(
        position = ChessRules.initialPosition(),
        history = emptyList(),
        selectedSquare = null,
        legalTargets = emptySet(),
        fenError = null,
      )
    }
    recalculateIfPlayerTurn()
  }

  fun loadFen(rawFen: String): Boolean {
    val parsed = ChessRules.parseFen(rawFen)
    if (parsed == null) {
      _state.update { it.copy(fenError = "Invalid FEN string") }
      return false
    }
    _state.update {
      it.copy(
        position = parsed,
        history = emptyList(),
        selectedSquare = null,
        legalTargets = emptySet(),
        fenError = null,
      )
    }
    recalculateIfPlayerTurn()
    return true
  }

  fun clearFenError() {
    _state.update { it.copy(fenError = null) }
  }

  fun currentFen(): String = ChessRules.toFen(_state.value.position)

  fun recalculateIfPlayerTurn() {
    searchJob?.cancel()
    val current = _state.value
    val pos = current.position

    when (pos.status) {
      GameStatus.CHECKMATE -> {
        _state.update {
          it.copy(advice = EngineAdvice(moveText = "Checkmate", tip = "Game over — checkmate"))
        }
        return
      }
      GameStatus.STALEMATE -> {
        _state.update {
          it.copy(advice = EngineAdvice(moveText = "Stalemate", tip = "Game drawn by stalemate"))
        }
        return
      }
      else -> Unit
    }

    if (pos.turn != current.playerSide) {
      val waitText = if (pos.turn == PieceColor.WHITE) "White to move" else "Black to move"
      val waitTip = "Tap opponent's move on the board"
      _state.update {
        it.copy(advice = EngineAdvice(moveText = waitText, suggestedMove = null, tip = waitTip, isThinking = false))
      }
      return
    }

    val strength = current.strength
    _state.update {
      it.copy(advice = it.advice.copy(moveText = "Thinking...", isThinking = true))
    }

    searchJob =
      scope.launch {
        val startedAt = System.currentTimeMillis()
        val result =
          withContext(Dispatchers.Default) {
            engine.findBestMove(pos, strength)
          }
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < 160L) {
          delay(160L - elapsed)
        }
        if (result == null) {
          _state.update {
            it.copy(advice = EngineAdvice(moveText = "No moves", tip = "No legal moves available"))
          }
          return@launch
        }
        val nextPos = ChessRules.applyMove(pos, result.move)
        val tip = ChessRules.generateTip(pos, result.move, nextPos)
        _state.update {
          it.copy(
            advice =
              EngineAdvice(
                moveText = result.move.toCoordinateText(),
                suggestedMove = result.move,
                tip = tip,
                isThinking = false,
              )
          )
        }
      }
  }

  companion object {
    @Volatile private var instance: ChessSessionRepository? = null

    fun getInstance(context: Context): ChessSessionRepository =
      instance
        ?: synchronized(this) {
          instance ?: ChessSessionRepository(context).also { instance = it }
        }
  }
}
