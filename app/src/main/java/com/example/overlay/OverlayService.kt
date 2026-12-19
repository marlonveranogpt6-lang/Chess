package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.data.ChessSessionRepository
import com.example.ui.components.ChessBoardView
import com.example.ui.components.FloatingMovePill
import com.example.ui.theme.CrimsonCheck
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SlateMateTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

class OverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

  private val lifecycleRegistry = LifecycleRegistry(this)
  private val savedStateRegistryController = SavedStateRegistryController.create(this)
  override val viewModelStore = ViewModelStore()

  override val lifecycle: Lifecycle
    get() = lifecycleRegistry

  override val savedStateRegistry: SavedStateRegistry
    get() = savedStateRegistryController.savedStateRegistry

  private lateinit var windowManager: WindowManager
  private lateinit var overlayParams: WindowManager.LayoutParams
  private var composeView: ComposeView? = null
  private lateinit var repository: ChessSessionRepository

  override fun onCreate() {
    super.onCreate()
    savedStateRegistryController.performRestore(null)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

    repository = ChessSessionRepository.getInstance(applicationContext)
    windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

    createNotificationChannel()
    startForegroundCompat()

    if (!canDrawOverlays(this)) {
      stopSelf()
      return
    }

    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    attachOverlayView()
    repository.setOverlayActive(true)
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      stopSelf()
      return START_NOT_STICKY
    }
    return START_STICKY
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    viewModelStore.clear()
    composeView?.let { view ->
      if (view.isAttachedToWindow) {
        windowManager.removeView(view)
      }
    }
    composeView = null
    if (::repository.isInitialized) {
      repository.setOverlayActive(false)
    }
    super.onDestroy()
  }

  private fun attachOverlayView() {
    val overlayType =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      } else {
        @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
      }

    overlayParams =
      WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        overlayType,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
          WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT,
      ).apply {
        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        x = 0
        y = (64 * resources.displayMetrics.density).roundToInt()
      }

    val view =
      ComposeView(this).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setViewTreeLifecycleOwner(this@OverlayService)
        setViewTreeSavedStateRegistryOwner(this@OverlayService)
        setViewTreeViewModelStoreOwner(this@OverlayService)

        setContent {
          SlateMateTheme {
            val state by repository.state.collectAsStateWithLifecycle()

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FloatingMovePill(
                advice = state.advice,
                playerSide = state.playerSide,
                isExpanded = state.isOverlayExpanded,
                pillOpacity = state.pillOpacity,
                onSwapSide = { repository.swapPlayerSide() },
                onToggleExpand = { repository.toggleOverlayExpanded() },
                onDragDelta = { dx, dy ->
                  val dm = resources.displayMetrics
                  val maxX = (dm.widthPixels / 2 - (60 * dm.density).roundToInt()).coerceAtLeast(48)
                  val maxY = (dm.heightPixels - (64 * dm.density).roundToInt()).coerceAtLeast(100)
                  overlayParams.x = (overlayParams.x + dx.roundToInt()).coerceIn(-maxX, maxX)
                  overlayParams.y = (overlayParams.y + dy.roundToInt()).coerceIn(0, maxY)
                  composeView?.let { attached ->
                    if (attached.isAttachedToWindow) {
                      windowManager.updateViewLayout(attached, overlayParams)
                    }
                  }
                },
              )

              AnimatedVisibility(
                visible = state.isOverlayExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
              ) {
                Surface(
                  modifier = Modifier.width(284.dp),
                  shape = RoundedCornerShape(16.dp),
                  color = SlateSurface.copy(alpha = 0.96f),
                  border = BorderStroke(1.dp, SlateBorder),
                  shadowElevation = 12.dp,
                ) {
                  Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = EmeraldBright,
                        modifier = Modifier.size(15.dp),
                      )
                      Text(
                        text = state.advice.tip.ifBlank { "Tap a piece to play moves" },
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                      )
                    }

                    ChessBoardView(
                      position = state.position,
                      selectedSquare = state.selectedSquare,
                      legalTargets = state.legalTargets,
                      suggestedMove = state.advice.suggestedMove,
                      showArrow = state.showArrow,
                      isFlipped = state.isBoardFlipped,
                      onSquareTap = { sq -> repository.onSquareTapped(sq) },
                    )

                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = SlateSurfaceElevated,
                      border = BorderStroke(1.dp, SlateBorder),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        IconButton(onClick = { repository.undoMove() }) {
                          Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = stringResource(R.string.cd_undo),
                            tint =
                              if (state.history.isNotEmpty()) TextPrimary else TextSecondary,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                        IconButton(onClick = { repository.flipBoard() }) {
                          Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = stringResource(R.string.cd_flip),
                            tint =
                              if (state.isBoardFlipped) EmeraldBright else TextPrimary,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                        IconButton(onClick = { repository.newGame() }) {
                          Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_new_game),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                        IconButton(
                          onClick = { stopSelf() },
                          modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_overlay),
                            tint = CrimsonCheck,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

    composeView = view
    windowManager.addView(view, overlayParams)
  }

  private fun startForegroundCompat() {
    val notification = buildNotification()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      startForeground(
        NOTIFICATION_ID,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
      )
    } else {
      startForeground(NOTIFICATION_ID, notification)
    }
  }

  private fun buildNotification(): Notification {
    val openIntent =
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        this,
        0,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val stopIntent = Intent(this, OverlayService::class.java).apply { action = ACTION_STOP }
    val stopPendingIntent =
      PendingIntent.getService(
        this,
        1,
        stopIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_stat_slatemate)
      .setContentTitle(getString(R.string.overlay_notif_title))
      .setContentText(getString(R.string.overlay_notif_text))
      .setContentIntent(openPendingIntent)
      .setOngoing(true)
      .setSilent(true)
      .addAction(0, getString(R.string.overlay_action_open), openPendingIntent)
      .addAction(0, getString(R.string.overlay_action_stop), stopPendingIntent)
      .build()
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          getString(R.string.overlay_notif_channel_name),
          NotificationManager.IMPORTANCE_LOW,
        ).apply {
          description = getString(R.string.overlay_notif_channel_desc)
          setShowBadge(false)
        }
      val nm = getSystemService(NotificationManager::class.java)
      nm.createNotificationChannel(channel)
    }
  }

  companion object {
    private const val CHANNEL_ID = "slatemate_overlay_channel"
    private const val NOTIFICATION_ID = 1042
    private const val ACTION_STOP = "com.example.overlay.ACTION_STOP"

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun start(context: Context) {
      if (!canDrawOverlays(context)) return
      val intent = Intent(context, OverlayService::class.java)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
      } else {
        context.startService(intent)
      }
    }

    fun stop(context: Context) {
      context.stopService(Intent(context, OverlayService::class.java))
    }
  }
}
