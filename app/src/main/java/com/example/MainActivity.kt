package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.overlay.OverlayService
import com.example.ui.ChessViewModel
import com.example.ui.components.ExpandedBoardPanel
import com.example.ui.components.FloatingMovePill
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateMateTheme
import com.example.ui.theme.SlateSurface
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val darkBarStyle = SystemBarStyle.dark(SlateBg.toArgb())
    enableEdgeToEdge(statusBarStyle = darkBarStyle, navigationBarStyle = darkBarStyle)
    setContent {
      SlateMateTheme {
        SlateMateScreen()
      }
    }
  }
}

@Composable
fun SlateMateScreen(viewModel: ChessViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  var hasOverlayPermission by remember {
    mutableStateOf(OverlayService.canDrawOverlays(context))
  }
  var pendingStartOverlay by remember { mutableStateOf(false) }

  val notificationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
      if (OverlayService.canDrawOverlays(context)) {
        OverlayService.start(context)
      }
    }

  val saveHtmlLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri ->
      if (uri != null) {
        val savedOk =
          runCatching {
            context.assets.open("slatemate.html").use { input ->
              context.contentResolver.openOutputStream(uri)?.use { output ->
                input.copyTo(output)
              } ?: error("OutputStream null")
            }
          }.isSuccess
        Toast.makeText(
          context,
          if (savedOk) context.getString(R.string.html_saved_toast)
          else context.getString(R.string.html_save_failed),
          Toast.LENGTH_SHORT,
        ).show()
      }
    }

  val overlayPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      val granted = OverlayService.canDrawOverlays(context)
      hasOverlayPermission = granted
      if (granted && pendingStartOverlay) {
        pendingStartOverlay = false
        if (
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
              PackageManager.PERMISSION_GRANTED
        ) {
          notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
          OverlayService.start(context)
        }
      }
    }

  LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
    hasOverlayPermission = OverlayService.canDrawOverlays(context)
  }

  BackHandler(enabled = state.isBoardExpanded) {
    viewModel.toggleBoardExpanded()
  }

  val startOrToggleOverlay = {
    if (state.isOverlayActive) {
      OverlayService.stop(context)
    } else if (OverlayService.canDrawOverlays(context)) {
      if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
      ) {
        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      } else {
        OverlayService.start(context)
      }
    } else {
      pendingStartOverlay = true
      val intent =
        Intent(
          Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
          Uri.parse("package:${context.packageName}"),
        )
      overlayPermissionLauncher.launch(intent)
    }
  }

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(SlateBg, SlateSurface.copy(alpha = 0.65f), SlateBg),
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    val density = LocalDensity.current
    val maxDragX = with(density) { (maxWidth - 220.dp).coerceAtLeast(48.dp).toPx() / 2f }
    val maxDragY = with(density) { (maxHeight - 80.dp).coerceAtLeast(64.dp).toPx() }

    var pillOffsetX by remember { mutableFloatStateOf(0f) }
    var pillOffsetY by remember { mutableFloatStateOf(0f) }

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Top,
    ) {
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
      ) {
        FloatingMovePill(
          advice = state.advice,
          playerSide = state.playerSide,
          isExpanded = state.isBoardExpanded,
          pillOpacity = state.pillOpacity,
          onSwapSide = { viewModel.swapPlayerSide() },
          onToggleExpand = { viewModel.toggleBoardExpanded() },
          onDragDelta = { dx, dy ->
            if (!state.isBoardExpanded) {
              pillOffsetX = (pillOffsetX + dx).coerceIn(-maxDragX, maxDragX)
              pillOffsetY = (pillOffsetY + dy).coerceIn(0f, maxDragY)
            }
          },
          modifier =
            Modifier.offset {
              if (state.isBoardExpanded) IntOffset.Zero
              else IntOffset(pillOffsetX.roundToInt(), pillOffsetY.roundToInt())
            },
        )
      }

      AnimatedVisibility(
        visible = state.isBoardExpanded,
        enter =
          fadeIn() +
            expandVertically(
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            ),
        exit =
          fadeOut() +
            shrinkVertically(
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            ),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Spacer(modifier = Modifier.height(12.dp))
          ExpandedBoardPanel(
            state = state,
            hasOverlayPermission = hasOverlayPermission,
            onSquareTap = { sq -> viewModel.onSquareTapped(sq) },
            onUndo = { viewModel.undoMove() },
            onFlip = { viewModel.flipBoard() },
            onNewGame = { viewModel.newGame() },
            onToggleOverlay = startOrToggleOverlay,
            onRequestOverlayPermission = startOrToggleOverlay,
            onSelectStrength = { strength -> viewModel.setStrength(strength) },
            onOpacityChange = { opacity -> viewModel.setPillOpacity(opacity) },
            onShowArrowChange = { show -> viewModel.setShowArrow(show) },
            onLoadFen = { fen -> viewModel.loadFen(fen) },
            onClearFenError = { viewModel.clearFenError() },
            onSaveHtml = { saveHtmlLauncher.launch("SlateMate.html") },
          )
        }
      }
    }
  }
}
