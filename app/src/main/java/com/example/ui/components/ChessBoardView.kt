package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.GameStatus
import com.example.chess.PieceType
import com.example.chess.squareName
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SquareCheck
import com.example.ui.theme.SquareDark
import com.example.ui.theme.SquareLastMove
import com.example.ui.theme.SquareLight
import com.example.ui.theme.SquareSelected
import com.example.ui.theme.TextMuted
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChessBoardView(
  position: ChessPosition,
  selectedSquare: Int?,
  legalTargets: Set<Int>,
  suggestedMove: ChessMove?,
  showArrow: Boolean,
  isFlipped: Boolean,
  onSquareTap: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val arrowProgress by
    animateFloatAsState(
      targetValue = if (showArrow && suggestedMove != null) 1f else 0f,
      animationSpec = tween(durationMillis = 220),
      label = "arrowProgress",
    )

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(10.dp))
        .border(1.dp, SlateBorder, RoundedCornerShape(10.dp))
        .testTag("chess_board")
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      for (visualRow in 0..7) {
        val rank = if (isFlipped) visualRow else 7 - visualRow
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
          for (visualCol in 0..7) {
            val file = if (isFlipped) 7 - visualCol else visualCol
            val sq = rank * 8 + file
            val isLight = (rank + file) % 2 != 0
            val piece = position.board[sq]
            val isSelected = selectedSquare == sq
            val isLastMove =
              position.lastMove != null &&
                (position.lastMove.from == sq || position.lastMove.to == sq)
            val isCheckKing =
              (position.status == GameStatus.CHECK || position.status == GameStatus.CHECKMATE) &&
                piece?.type == PieceType.KING &&
                piece.color == position.turn
            val isLegalTarget = sq in legalTargets

            val baseColor = if (isLight) SquareLight else SquareDark
            val overlayColor =
              when {
                isSelected -> SquareSelected.copy(alpha = 0.72f)
                isCheckKing -> SquareCheck
                isLastMove -> SquareLastMove
                else -> Color.Transparent
              }

            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .background(baseColor)
                  .background(overlayColor)
                  .clickable { onSquareTap(sq) }
                  .testTag("square_${squareName(sq)}"),
              contentAlignment = Alignment.Center,
            ) {
              // Rank label along left edge
              if (visualCol == 0) {
                Text(
                  text = ('1' + rank).toString(),
                  color = TextMuted.copy(alpha = 0.85f),
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 9.sp,
                  modifier = Modifier.align(Alignment.TopStart).padding(start = 2.dp, top = 1.dp),
                )
              }
              // File label along bottom edge
              if (visualRow == 7) {
                Text(
                  text = ('a' + file).toString(),
                  color = TextMuted.copy(alpha = 0.85f),
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 9.sp,
                  modifier = Modifier.align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 1.dp),
                )
              }

              if (piece != null) {
                ChessPieceGraphic(piece = piece)
              }

              if (isLegalTarget) {
                if (piece != null) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxSize(0.86f)
                        .border(2.5.dp, EmeraldBright.copy(alpha = 0.85f), CircleShape)
                  )
                } else {
                  Box(
                    modifier =
                      Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(EmeraldBright.copy(alpha = 0.72f))
                  )
                }
              }
            }
          }
        }
      }
    }

    // Translucent emerald suggestion arrow overlay
    if (arrowProgress > 0.01f && suggestedMove != null) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val sqSize = size.width / 8f

        fun centerOf(sq: Int): Offset {
          val file = sq % 8
          val rank = sq / 8
          val col = if (isFlipped) 7 - file else file
          val row = if (isFlipped) rank else 7 - rank
          return Offset((col + 0.5f) * sqSize, (row + 0.5f) * sqSize)
        }

        val start = centerOf(suggestedMove.from)
        val fullEnd = centerOf(suggestedMove.to)
        val end =
          Offset(
            x = start.x + (fullEnd.x - start.x) * arrowProgress,
            y = start.y + (fullEnd.y - start.y) * arrowProgress,
          )

        val dx = end.x - start.x
        val dy = end.y - start.y
        val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (len > 4f) {
          val angle = atan2(dy, dx)
          val headLen = sqSize * 0.36f
          val shorten = headLen * 0.55f
          val lineEnd =
            Offset(
              x = end.x - cos(angle) * shorten,
              y = end.y - sin(angle) * shorten,
            )
          val arrowColor = EmeraldBright.copy(alpha = 0.68f * arrowProgress)

          drawLine(
            color = arrowColor,
            start = start,
            end = lineEnd,
            strokeWidth = sqSize * 0.16f,
            cap = StrokeCap.Round,
          )

          val wingAngle = 0.52f
          val p1 =
            Offset(
              x = end.x - headLen * cos(angle - wingAngle),
              y = end.y - headLen * sin(angle - wingAngle),
            )
          val p2 =
            Offset(
              x = end.x - headLen * cos(angle + wingAngle),
              y = end.y - headLen * sin(angle + wingAngle),
            )
          val headPath =
            Path().apply {
              moveTo(end.x, end.y)
              lineTo(p1.x, p1.y)
              lineTo(p2.x, p2.y)
              close()
            }
          drawPath(path = headPath, color = arrowColor)
        }
      }
    }
  }
}
