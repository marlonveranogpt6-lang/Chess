package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.EngineAdvice
import com.example.chess.PieceColor
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BlackPieceFill
import com.example.ui.theme.BlackPieceStroke
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePillBg
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhitePieceFill

@Composable
fun FloatingMovePill(
  advice: EngineAdvice,
  playerSide: PieceColor,
  isExpanded: Boolean,
  pillOpacity: Float,
  onSwapSide: () -> Unit,
  onToggleExpand: () -> Unit,
  onDragDelta: (dx: Float, dy: Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor = SlatePillBg.copy(alpha = pillOpacity.coerceIn(0.30f, 1.0f))
  val borderColor = SlateBorder.copy(alpha = (pillOpacity + 0.12f).coerceAtMost(1.0f))

  val moveColor: Color =
    when {
      advice.isThinking -> AmberWarning
      advice.suggestedMove != null -> EmeraldBright
      else -> TextSecondary
    }

  val swapSideLabel =
    if (playerSide == PieceColor.WHITE) stringResource(R.string.you_white)
    else stringResource(R.string.you_black)

  Surface(
    modifier =
      modifier
        .testTag("floating_move_pill")
        .pointerInput(Unit) {
          detectDragGestures { change, dragAmount ->
            change.consume()
            onDragDelta(dragAmount.x, dragAmount.y)
          }
        },
    shape = RoundedCornerShape(28.dp),
    color = bgColor,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      IconButton(
        onClick = onSwapSide,
        modifier = Modifier.testTag("pill_swap_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = "${stringResource(R.string.cd_swap_side)}: $swapSideLabel",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp),
          )
          Box(
            modifier =
              Modifier
                .align(Alignment.BottomEnd)
                .size(8.dp)
                .clip(CircleShape)
                .background(if (playerSide == PieceColor.WHITE) WhitePieceFill else BlackPieceFill)
                .border(
                  width = 1.dp,
                  color =
                    if (playerSide == PieceColor.WHITE) SlateBorder else BlackPieceStroke,
                  shape = CircleShape,
                )
          )
        }
      }

      Text(
        text = advice.moveText.ifBlank { stringResource(R.string.thinking) },
        color = moveColor,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
          Modifier
            .defaultMinSize(minWidth = 88.dp)
            .padding(horizontal = 6.dp)
            .testTag("pill_move_text"),
      )

      IconButton(
        onClick = onToggleExpand,
        modifier = Modifier.testTag("pill_expand_button"),
      ) {
        Icon(
          imageVector = if (isExpanded) Icons.Rounded.Remove else Icons.Rounded.Add,
          contentDescription = stringResource(R.string.cd_expand_board),
          tint = EmeraldBright,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
