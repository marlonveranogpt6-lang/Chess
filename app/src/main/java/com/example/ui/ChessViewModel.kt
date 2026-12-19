package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.chess.EngineStrength
import com.example.data.ChessSessionRepository
import com.example.data.ChessUiState
import kotlinx.coroutines.flow.StateFlow

class ChessViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = ChessSessionRepository.getInstance(application)
  val uiState: StateFlow<ChessUiState> = repository.state

  fun toggleBoardExpanded() = repository.toggleBoardExpanded()
  fun swapPlayerSide() = repository.swapPlayerSide()
  fun flipBoard() = repository.flipBoard()
  fun undoMove() = repository.undoMove()
  fun newGame() = repository.newGame()
  fun onSquareTapped(square: Int) = repository.onSquareTapped(square)
  fun setStrength(strength: EngineStrength) = repository.setStrength(strength)
  fun setPillOpacity(opacity: Float) = repository.setPillOpacity(opacity)
  fun setShowArrow(show: Boolean) = repository.setShowArrow(show)
  fun loadFen(fen: String): Boolean = repository.loadFen(fen)
  fun clearFenError() = repository.clearFenError()
  fun currentFen(): String = repository.currentFen()
}
