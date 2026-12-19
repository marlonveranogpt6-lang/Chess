package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.EngineStrength
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.data.ChessUiState
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BlackPieceFill
import com.example.ui.theme.BlackPieceStroke
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhitePieceFill
import kotlin.math.roundToInt

@Composable
fun ExpandedBoardPanel(
  state: ChessUiState,
  hasOverlayPermission: Boolean,
  onSquareTap: (Int) -> Unit,
  onUndo: () -> Unit,
  onFlip: () -> Unit,
  onNewGame: () -> Unit,
  onToggleOverlay: () -> Unit,
  onRequestOverlayPermission: () -> Unit,
  onSelectStrength: (EngineStrength) -> Unit,
  onOpacityChange: (Float) -> Unit,
  onShowArrowChange: (Boolean) -> Unit,
  onLoadFen: (String) -> Boolean,
  onClearFenError: () -> Unit,
  onSaveHtml: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var fenInput by remember { mutableStateOf("") }

  Surface(
    modifier = modifier.fillMaxWidth().widthIn(max = 460.dp).testTag("expanded_board_panel"),
    shape = RoundedCornerShape(18.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, SlateBorder),
    shadowElevation = 10.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Status & Side header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(
                  if (state.playerSide == PieceColor.WHITE) WhitePieceFill else BlackPieceFill
                )
                .border(
                  1.dp,
                  if (state.playerSide == PieceColor.WHITE) SlateBorder else BlackPieceStroke,
                  CircleShape,
                )
          )
          Text(
            text =
              if (state.playerSide == PieceColor.WHITE) stringResource(R.string.you_white)
              else stringResource(R.string.you_black),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }

        val statusText =
          when (state.position.status) {
            GameStatus.CHECKMATE -> stringResource(R.string.status_checkmate)
            GameStatus.STALEMATE -> stringResource(R.string.status_stalemate)
            GameStatus.CHECK -> stringResource(R.string.status_check)
            GameStatus.PLAYING ->
              if (state.position.turn == PieceColor.WHITE) "White turn" else "Black turn"
          }
        val statusColor =
          when (state.position.status) {
            GameStatus.CHECK,
            GameStatus.CHECKMATE -> CrimsonCheck
            GameStatus.STALEMATE -> AmberWarning
            GameStatus.PLAYING -> TextSecondary
          }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = SlateSurfaceElevated,
          border = BorderStroke(1.dp, SlateBorder),
        ) {
          Text(
            text = statusText,
            color = statusColor,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // 1-Line Learning Tip (ONLY inside expanded panel)
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("learning_tip_banner"),
        shape = RoundedCornerShape(10.dp),
        color = EmeraldGlow.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Lightbulb,
            contentDescription = null,
            tint = EmeraldBright,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = state.advice.tip.ifBlank { "Tap a piece to play moves" },
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Interactive 8x8 Board
      ChessBoardView(
        position = state.position,
        selectedSquare = state.selectedSquare,
        legalTargets = state.legalTargets,
        suggestedMove = state.advice.suggestedMove,
        showArrow = state.showArrow,
        isFlipped = state.isBoardFlipped,
        onSquareTap = onSquareTap,
      )

      // Primary action row: Undo, Flip, New, Overlay
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        BoardActionChip(
          icon = Icons.AutoMirrored.Rounded.Undo,
          label = stringResource(R.string.btn_undo),
          enabled = state.history.isNotEmpty(),
          active = false,
          onClick = onUndo,
          modifier = Modifier.weight(1f).testTag("action_undo_button"),
        )
        BoardActionChip(
          icon = Icons.Rounded.SwapVert,
          label = stringResource(R.string.btn_flip),
          enabled = true,
          active = state.isBoardFlipped,
          onClick = onFlip,
          modifier = Modifier.weight(1f).testTag("action_flip_button"),
        )
        BoardActionChip(
          icon = Icons.Rounded.Refresh,
          label = stringResource(R.string.btn_new),
          enabled = true,
          active = false,
          onClick = onNewGame,
          modifier = Modifier.weight(1f).testTag("action_new_game_button"),
        )
        BoardActionChip(
          icon = Icons.Rounded.Layers,
          label = "Overlay",
          enabled = true,
          active = state.isOverlayActive,
          onClick = {
            if (hasOverlayPermission || state.isOverlayActive) {
              onToggleOverlay()
            } else {
              onRequestOverlayPermission()
            }
          },
          modifier = Modifier.weight(1.1f).testTag("action_overlay_button"),
        )
      }

      // Overlay Permission Hint (if not granted yet)
      if (!hasOverlayPermission) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          color = SlateSurfaceElevated,
          border = BorderStroke(1.dp, SlateBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = stringResource(R.string.overlay_permission_title),
                color = TextPrimary,
                style = MaterialTheme.typography.labelMedium,
              )
              Text(
                text = stringResource(R.string.overlay_permission_desc),
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 14.sp,
              )
            }
            Button(
              onClick = onRequestOverlayPermission,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = EmeraldPrimary,
                  contentColor = SlateBg,
                ),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("grant_overlay_button"),
            ) {
              Text(text = "Allow", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }

      // Engine Strength Selector
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = stringResource(R.string.label_strength),
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          EngineStrength.entries.forEach { strength ->
            val selected = state.strength == strength
            Surface(
              modifier =
                Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onSelectStrength(strength) }
                  .testTag("strength_${strength.name.lowercase()}"),
              shape = RoundedCornerShape(10.dp),
              color = if (selected) EmeraldGlow else SlateSurfaceElevated,
              border =
                BorderStroke(
                  1.dp,
                  if (selected) EmeraldPrimary else SlateBorder,
                ),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                  text = strength.label,
                  color = if (selected) EmeraldBright else TextSecondary,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
              }
            }
          }
        }
      }

      // Show Arrow toggle + Pill Opacity slider
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.label_show_arrow),
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )
        Switch(
          checked = state.showArrow,
          onCheckedChange = onShowArrowChange,
          modifier = Modifier.testTag("show_arrow_switch"),
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = SlateBg,
              checkedTrackColor = EmeraldPrimary,
              uncheckedThumbColor = TextSecondary,
              uncheckedTrackColor = SlateSurfaceElevated,
              uncheckedBorderColor = SlateBorder,
            ),
        )
      }

      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.label_opacity),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
          Text(
            text = "${(state.pillOpacity * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldBright,
          )
        }
        Slider(
          value = state.pillOpacity,
          onValueChange = onOpacityChange,
          valueRange = 0.30f..1.0f,
          modifier = Modifier.fillMaxWidth().testTag("pill_opacity_slider"),
          colors =
            SliderDefaults.colors(
              thumbColor = EmeraldBright,
              activeTrackColor = EmeraldPrimary,
              inactiveTrackColor = SlateSurfaceElevated,
            ),
        )
      }

      // Paste FEN row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = fenInput,
          onValueChange = {
            fenInput = it
            if (state.fenError != null) onClearFenError()
          },
          placeholder = {
            Text(
              text = stringResource(R.string.label_paste_fen),
              color = TextMuted,
              fontSize = 12.sp,
            )
          },
          singleLine = true,
          textStyle =
            MaterialTheme.typography.labelSmall.copy(
              color = TextPrimary,
              fontFamily = JetBrainsMonoFamily,
            ),
          isError = state.fenError != null,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = EmeraldPrimary,
              unfocusedBorderColor = SlateBorder,
              focusedContainerColor = SlateBg,
              unfocusedContainerColor = SlateBg,
              cursorColor = EmeraldBright,
            ),
          modifier = Modifier.weight(1f).testTag("fen_input"),
        )
        OutlinedButton(
          onClick = {
            if (fenInput.isNotBlank() && onLoadFen(fenInput)) {
              fenInput = ""
            }
          },
          border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.65f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldBright),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("load_fen_button"),
        ) {
          Text(
            text = stringResource(R.string.btn_load_fen),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
      if (state.fenError != null) {
        Text(
          text = state.fenError,
          color = CrimsonCheck,
          style = MaterialTheme.typography.labelSmall,
        )
      }

      OutlinedButton(
        onClick = onSaveHtml,
        border = BorderStroke(1.dp, SlateBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier =
          Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("action_save_html_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Download,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.btn_save_html),
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
        )
      }
    }
  }
}

@Composable
private fun BoardActionChip(
  icon: ImageVector,
  label: String,
  enabled: Boolean,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg =
    when {
      active -> EmeraldGlow
      else -> SlateSurfaceElevated
    }
  val border =
    when {
      active -> EmeraldPrimary
      else -> SlateBorder
    }
  val tint =
    when {
      !enabled -> TextMuted
      active -> EmeraldBright
      else -> TextPrimary
    }

  Surface(
    modifier =
      modifier
        .defaultMinSize(minHeight = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable(enabled = enabled, onClick = onClick),
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        color = tint,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
