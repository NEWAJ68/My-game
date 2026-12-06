package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.PlayerCharacter
import com.example.game.ScoreBoard
import com.example.game.SymbolStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.gamePreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "happy_tic_tac_toe_prefs"
)

data class StoredGameData(
    val animalScores: ScoreBoard = ScoreBoard(),
    val classicScores: ScoreBoard = ScoreBoard(),
    val familyScores: ScoreBoard = ScoreBoard(),
    val symbolStyle: SymbolStyle = SymbolStyle.ANIMALS,
    val soundEnabled: Boolean = true
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val LION_WINS = intPreferencesKey("lion_wins")
        val PANDA_WINS = intPreferencesKey("panda_wins")
        val DRAWS = intPreferencesKey("draws")
        val CLASSIC_X_WINS = intPreferencesKey("classic_x_wins")
        val CLASSIC_O_WINS = intPreferencesKey("classic_o_wins")
        val CLASSIC_DRAWS = intPreferencesKey("classic_draws")
        val SUNU_WINS = intPreferencesKey("sunu_wins")
        val PAPA_WINS = intPreferencesKey("papa_wins")
        val FAMILY_DRAWS = intPreferencesKey("family_draws")
        val SYMBOL_STYLE = stringPreferencesKey("symbol_style")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val storedDataFlow: Flow<StoredGameData> = context.gamePreferencesDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val savedStyle = runCatching {
                prefs[Keys.SYMBOL_STYLE]?.let { SymbolStyle.valueOf(it) }
            }.getOrNull() ?: SymbolStyle.ANIMALS

            StoredGameData(
                animalScores = ScoreBoard(
                    lionWins = prefs[Keys.LION_WINS] ?: 0,
                    pandaWins = prefs[Keys.PANDA_WINS] ?: 0,
                    draws = prefs[Keys.DRAWS] ?: 0
                ),
                classicScores = ScoreBoard(
                    lionWins = prefs[Keys.CLASSIC_X_WINS] ?: 0,
                    pandaWins = prefs[Keys.CLASSIC_O_WINS] ?: 0,
                    draws = prefs[Keys.CLASSIC_DRAWS] ?: 0
                ),
                familyScores = ScoreBoard(
                    lionWins = prefs[Keys.SUNU_WINS] ?: 0,
                    pandaWins = prefs[Keys.PAPA_WINS] ?: 0,
                    draws = prefs[Keys.FAMILY_DRAWS] ?: 0
                ),
                symbolStyle = savedStyle,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
            )
        }

    suspend fun setSymbolStyle(style: SymbolStyle) {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.SYMBOL_STYLE] = style.name
        }
    }

    suspend fun recordWin(winner: PlayerCharacter, style: SymbolStyle) {
        context.gamePreferencesDataStore.edit { prefs ->
            when (style) {
                SymbolStyle.ANIMALS -> when (winner) {
                    PlayerCharacter.LION -> prefs[Keys.LION_WINS] = (prefs[Keys.LION_WINS] ?: 0) + 1
                    PlayerCharacter.PANDA -> prefs[Keys.PANDA_WINS] = (prefs[Keys.PANDA_WINS] ?: 0) + 1
                }
                SymbolStyle.CLASSIC_XO -> when (winner) {
                    PlayerCharacter.LION -> prefs[Keys.CLASSIC_X_WINS] = (prefs[Keys.CLASSIC_X_WINS] ?: 0) + 1
                    PlayerCharacter.PANDA -> prefs[Keys.CLASSIC_O_WINS] = (prefs[Keys.CLASSIC_O_WINS] ?: 0) + 1
                }
                SymbolStyle.SUNU_PAPA -> when (winner) {
                    PlayerCharacter.LION -> prefs[Keys.SUNU_WINS] = (prefs[Keys.SUNU_WINS] ?: 0) + 1
                    PlayerCharacter.PANDA -> prefs[Keys.PAPA_WINS] = (prefs[Keys.PAPA_WINS] ?: 0) + 1
                }
            }
        }
    }

    suspend fun recordDraw(style: SymbolStyle) {
        context.gamePreferencesDataStore.edit { prefs ->
            when (style) {
                SymbolStyle.ANIMALS -> prefs[Keys.DRAWS] = (prefs[Keys.DRAWS] ?: 0) + 1
                SymbolStyle.CLASSIC_XO -> prefs[Keys.CLASSIC_DRAWS] = (prefs[Keys.CLASSIC_DRAWS] ?: 0) + 1
                SymbolStyle.SUNU_PAPA -> prefs[Keys.FAMILY_DRAWS] = (prefs[Keys.FAMILY_DRAWS] ?: 0) + 1
            }
        }
    }

    suspend fun resetScores(style: SymbolStyle) {
        context.gamePreferencesDataStore.edit { prefs ->
            when (style) {
                SymbolStyle.ANIMALS -> {
                    prefs[Keys.LION_WINS] = 0
                    prefs[Keys.PANDA_WINS] = 0
                    prefs[Keys.DRAWS] = 0
                }
                SymbolStyle.CLASSIC_XO -> {
                    prefs[Keys.CLASSIC_X_WINS] = 0
                    prefs[Keys.CLASSIC_O_WINS] = 0
                    prefs[Keys.CLASSIC_DRAWS] = 0
                }
                SymbolStyle.SUNU_PAPA -> {
                    prefs[Keys.SUNU_WINS] = 0
                    prefs[Keys.PAPA_WINS] = 0
                    prefs[Keys.FAMILY_DRAWS] = 0
                }
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gamePreferencesDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }
}
