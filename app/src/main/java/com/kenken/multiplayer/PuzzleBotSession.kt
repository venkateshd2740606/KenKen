package com.kenken.multiplayer

import com.kenken.domain.model.KenKenGame
import com.kenken.domain.model.Difficulty
import com.kenken.domain.model.MultiplayerMode
import com.kenken.domain.model.MultiplayerSession
import com.kenken.engine.KenKenEngine
import com.kenken.engine.KenKenGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: KenKenGame? = null
    private var botGame: KenKenGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = KenKenGenerator.generate(seed, 1, difficulty)
        val game = KenKenEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): KenKenGame? = playerGame

    fun applyPlayerDigit(row: Int, col: Int, digit: Int): KenKenGame? {
        val game = playerGame ?: return null
        val updated = KenKenEngine.setDigit(game, row, col, digit)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): KenKenGame? {
        val game = botGame ?: return null
        val hint = KenKenEngine.getHintMove(game) ?: return game
        val updated = KenKenEngine.setDigit(game, hint.first, hint.second, hint.third)
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + if (updated.isCompleted) 1 else 0,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = KenKenGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = KenKenEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
