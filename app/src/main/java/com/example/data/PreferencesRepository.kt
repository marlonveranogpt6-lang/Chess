package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.EngineStrength
import com.example.chess.PieceColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "slatemate_prefs")

data class UserPrefs(
  val pillOpacity: Float = 0.94f,
  val strength: EngineStrength = EngineStrength.MEDIUM,
  val showArrow: Boolean = true,
  val playerSide: PieceColor = PieceColor.WHITE,
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val PILL_OPACITY = floatPreferencesKey("pill_opacity")
    val STRENGTH = stringPreferencesKey("engine_strength")
    val SHOW_ARROW = booleanPreferencesKey("show_arrow")
    val PLAYER_SIDE = stringPreferencesKey("player_side")
  }

  val prefsFlow: Flow<UserPrefs> =
    context.dataStore.data.map { prefs ->
      val opacity = (prefs[Keys.PILL_OPACITY] ?: 0.94f).coerceIn(0.30f, 1.0f)
      val strength =
        prefs[Keys.STRENGTH]?.let { name ->
          EngineStrength.entries.firstOrNull { it.name == name }
        } ?: EngineStrength.MEDIUM
      val showArrow = prefs[Keys.SHOW_ARROW] ?: true
      val playerSide =
        prefs[Keys.PLAYER_SIDE]?.let { name ->
          PieceColor.entries.firstOrNull { it.name == name }
        } ?: PieceColor.WHITE
      UserPrefs(
        pillOpacity = opacity,
        strength = strength,
        showArrow = showArrow,
        playerSide = playerSide,
      )
    }

  suspend fun setPillOpacity(value: Float) {
    context.dataStore.edit { it[Keys.PILL_OPACITY] = value.coerceIn(0.30f, 1.0f) }
  }

  suspend fun setStrength(strength: EngineStrength) {
    context.dataStore.edit { it[Keys.STRENGTH] = strength.name }
  }

  suspend fun setShowArrow(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_ARROW] = show }
  }

  suspend fun setPlayerSide(side: PieceColor) {
    context.dataStore.edit { it[Keys.PLAYER_SIDE] = side.name }
  }
}
