package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.ui.theme.BlackPieceFill
import com.example.ui.theme.BlackPieceStroke
import com.example.ui.theme.WhitePieceFill
import com.example.ui.theme.WhitePieceStroke

@Composable
fun ChessPieceGraphic(piece: Piece, modifier: Modifier = Modifier) {
  val fill = if (piece.color == PieceColor.WHITE) WhitePieceFill else BlackPieceFill
  val stroke = if (piece.color == PieceColor.WHITE) WhitePieceStroke else BlackPieceStroke
  val accent = if (piece.color == PieceColor.WHITE) WhitePieceStroke else Color(0xFFCBD5E1)

  Canvas(modifier = modifier.fillMaxSize().padding(4.dp)) {
    val w = size.width
    val h = size.height
    val strokeW = (w * 0.055f).coerceAtLeast(1.4f)

    when (piece.type) {
      PieceType.PAWN -> drawPawn(w, h, fill, stroke, strokeW)
      PieceType.ROOK -> drawRook(w, h, fill, stroke, accent, strokeW)
      PieceType.KNIGHT -> drawKnight(w, h, fill, stroke, accent, strokeW)
      PieceType.BISHOP -> drawBishop(w, h, fill, stroke, accent, strokeW)
      PieceType.QUEEN -> drawQueen(w, h, fill, stroke, accent, strokeW)
      PieceType.KING -> drawKing(w, h, fill, stroke, accent, strokeW)
    }
  }
}

private fun DrawScope.drawShape(path: Path, fill: Color, stroke: Color, strokeW: Float) {
  drawPath(path = path, color = fill, style = Fill)
  drawPath(
    path = path,
    color = stroke,
    style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawPawn(w: Float, h: Float, fill: Color, stroke: Color, strokeW: Float) {
  val body =
    Path().apply {
      moveTo(w * 0.24f, h * 0.86f)
      lineTo(w * 0.76f, h * 0.86f)
      lineTo(w * 0.72f, h * 0.74f)
      lineTo(w * 0.61f, h * 0.68f)
      cubicTo(w * 0.56f, h * 0.56f, w * 0.57f, h * 0.45f, w * 0.55f, h * 0.40f)
      lineTo(w * 0.45f, h * 0.40f)
      cubicTo(w * 0.43f, h * 0.45f, w * 0.44f, h * 0.56f, w * 0.39f, h * 0.68f)
      lineTo(w * 0.28f, h * 0.74f)
      close()
    }
  drawShape(body, fill, stroke, strokeW)

  val headRadius = w * 0.16f
  val headCenter = Offset(w * 0.5f, h * 0.27f)
  drawCircle(color = fill, radius = headRadius, center = headCenter)
  drawCircle(color = stroke, radius = headRadius, center = headCenter, style = Stroke(width = strokeW))
}

private fun DrawScope.drawRook(
  w: Float,
  h: Float,
  fill: Color,
  stroke: Color,
  accent: Color,
  strokeW: Float,
) {
  val path =
    Path().apply {
      moveTo(w * 0.22f, h * 0.86f)
      lineTo(w * 0.78f, h * 0.86f)
      lineTo(w * 0.74f, h * 0.73f)
      lineTo(w * 0.67f, h * 0.68f)
      lineTo(w * 0.67f, h * 0.34f)
      lineTo(w * 0.75f, h * 0.28f)
      lineTo(w * 0.75f, h * 0.14f)
      lineTo(w * 0.63f, h * 0.14f)
      lineTo(w * 0.63f, h * 0.22f)
      lineTo(w * 0.55f, h * 0.22f)
      lineTo(w * 0.55f, h * 0.14f)
      lineTo(w * 0.45f, h * 0.14f)
      lineTo(w * 0.45f, h * 0.22f)
      lineTo(w * 0.37f, h * 0.22f)
      lineTo(w * 0.37f, h * 0.14f)
      lineTo(w * 0.25f, h * 0.14f)
      lineTo(w * 0.25f, h * 0.28f)
      lineTo(w * 0.33f, h * 0.34f)
      lineTo(w * 0.33f, h * 0.68f)
      lineTo(w * 0.26f, h * 0.73f)
      close()
    }
  drawShape(path, fill, stroke, strokeW)
  drawLine(
    color = accent,
    start = Offset(w * 0.33f, h * 0.68f),
    end = Offset(w * 0.67f, h * 0.68f),
    strokeWidth = strokeW * 0.8f,
  )
}

private fun DrawScope.drawKnight(
  w: Float,
  h: Float,
  fill: Color,
  stroke: Color,
  accent: Color,
  strokeW: Float,
) {
  val path =
    Path().apply {
      moveTo(w * 0.22f, h * 0.86f)
      lineTo(w * 0.78f, h * 0.86f)
      lineTo(w * 0.74f, h * 0.74f)
      cubicTo(w * 0.74f, h * 0.50f, w * 0.68f, h * 0.26f, w * 0.54f, h * 0.16f)
      lineTo(w * 0.49f, h * 0.10f)
      lineTo(w * 0.43f, h * 0.18f)
      lineTo(w * 0.36f, h * 0.13f)
      lineTo(w * 0.36f, h * 0.22f)
      lineTo(w * 0.21f, h * 0.38f)
      lineTo(w * 0.24f, h * 0.47f)
      lineTo(w * 0.35f, h * 0.44f)
      lineTo(w * 0.46f, h * 0.39f)
      cubicTo(w * 0.44f, h * 0.52f, w * 0.32f, h * 0.61f, w * 0.26f, h * 0.74f)
      close()
    }
  drawShape(path, fill, stroke, strokeW)
  drawCircle(color = accent, radius = w * 0.032f, center = Offset(w * 0.36f, h * 0.29f))
}

private fun DrawScope.drawBishop(
  w: Float,
  h: Float,
  fill: Color,
  stroke: Color,
  accent: Color,
  strokeW: Float,
) {
  val path =
    Path().apply {
      moveTo(w * 0.23f, h * 0.86f)
      lineTo(w * 0.77f, h * 0.86f)
      lineTo(w * 0.72f, h * 0.74f)
      lineTo(w * 0.62f, h * 0.68f)
      cubicTo(w * 0.70f, h * 0.52f, w * 0.66f, h * 0.32f, w * 0.50f, h * 0.20f)
      cubicTo(w * 0.34f, h * 0.32f, w * 0.30f, h * 0.52f, w * 0.38f, h * 0.68f)
      lineTo(w * 0.28f, h * 0.74f)
      close()
    }
  drawShape(path, fill, stroke, strokeW)
  drawCircle(color = fill, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.14f))
  drawCircle(
    color = stroke,
    radius = w * 0.06f,
    center = Offset(w * 0.50f, h * 0.14f),
    style = Stroke(width = strokeW),
  )
  drawLine(
    color = accent,
    start = Offset(w * 0.44f, h * 0.37f),
    end = Offset(w * 0.56f, h * 0.50f),
    strokeWidth = strokeW * 0.9f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawQueen(
  w: Float,
  h: Float,
  fill: Color,
  stroke: Color,
  accent: Color,
  strokeW: Float,
) {
  val path =
    Path().apply {
      moveTo(w * 0.22f, h * 0.86f)
      lineTo(w * 0.78f, h * 0.86f)
      lineTo(w * 0.73f, h * 0.73f)
      lineTo(w * 0.83f, h * 0.30f)
      lineTo(w * 0.66f, h * 0.46f)
      lineTo(w * 0.62f, h * 0.20f)
      lineTo(w * 0.53f, h * 0.44f)
      lineTo(w * 0.50f, h * 0.16f)
      lineTo(w * 0.47f, h * 0.44f)
      lineTo(w * 0.38f, h * 0.20f)
      lineTo(w * 0.34f, h * 0.46f)
      lineTo(w * 0.17f, h * 0.30f)
      lineTo(w * 0.27f, h * 0.73f)
      close()
    }
  drawShape(path, fill, stroke, strokeW)
  val tips =
    listOf(
      Offset(w * 0.17f, h * 0.27f),
      Offset(w * 0.37f, h * 0.18f),
      Offset(w * 0.50f, h * 0.14f),
      Offset(w * 0.63f, h * 0.18f),
      Offset(w * 0.83f, h * 0.27f),
    )
  for (tip in tips) {
    drawCircle(color = fill, radius = w * 0.042f, center = tip)
    drawCircle(color = stroke, radius = w * 0.042f, center = tip, style = Stroke(width = strokeW * 0.8f))
  }
  drawRoundRect(
    color = accent,
    topLeft = Offset(w * 0.27f, h * 0.71f),
    size = Size(w * 0.46f, h * 0.05f),
    cornerRadius = CornerRadius(4f, 4f),
  )
}

private fun DrawScope.drawKing(
  w: Float,
  h: Float,
  fill: Color,
  stroke: Color,
  accent: Color,
  strokeW: Float,
) {
  // Cross
  drawLine(
    color = stroke,
    start = Offset(w * 0.50f, h * 0.09f),
    end = Offset(w * 0.50f, h * 0.27f),
    strokeWidth = strokeW * 1.4f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = stroke,
    start = Offset(w * 0.41f, h * 0.17f),
    end = Offset(w * 0.59f, h * 0.17f),
    strokeWidth = strokeW * 1.4f,
    cap = StrokeCap.Round,
  )

  val path =
    Path().apply {
      moveTo(w * 0.22f, h * 0.86f)
      lineTo(w * 0.78f, h * 0.86f)
      lineTo(w * 0.74f, h * 0.73f)
      cubicTo(w * 0.84f, h * 0.52f, w * 0.80f, h * 0.31f, w * 0.62f, h * 0.31f)
      cubicTo(w * 0.55f, h * 0.31f, w * 0.52f, h * 0.36f, w * 0.50f, h * 0.38f)
      cubicTo(w * 0.48f, h * 0.36f, w * 0.45f, h * 0.31f, w * 0.38f, h * 0.31f)
      cubicTo(w * 0.20f, h * 0.31f, w * 0.16f, h * 0.52f, w * 0.26f, h * 0.73f)
      close()
    }
  drawShape(path, fill, stroke, strokeW)
  drawLine(
    color = accent,
    start = Offset(w * 0.29f, h * 0.71f),
    end = Offset(w * 0.71f, h * 0.71f),
    strokeWidth = strokeW * 0.9f,
  )
}
