package com.wingedsheep.gameserver.persistence

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.gameserver.lobby.LobbyGameMode
import com.wingedsheep.gameserver.lobby.LobbyPlayerState
import com.wingedsheep.gameserver.lobby.LobbyState
import com.wingedsheep.gameserver.lobby.TournamentFormat
import com.wingedsheep.gameserver.lobby.TournamentLobby
import com.wingedsheep.gameserver.cube.CubeBoosterStyle
import com.wingedsheep.gameserver.cube.ResolvedCube
import com.wingedsheep.gameserver.persistence.dto.*
import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.gameserver.sealed.SealedPlayerState
import com.wingedsheep.gameserver.sealed.SealedSession
import com.wingedsheep.gameserver.sealed.SealedSessionState
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.gameserver.tournament.PlayerStanding
import com.wingedsheep.gameserver.tournament.TournamentManager
import com.wingedsheep.gameserver.tournament.TournamentMatch
import com.wingedsheep.gameserver.tournament.TournamentRound
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.Rarity

// ============================================================================
// TournamentLobby Conversion
// ============================================================================

/**
 * Converts a TournamentLobby to its persistent representation.
 */
fun TournamentLobby.toPersistent(): PersistentTournamentLobby {
    return PersistentTournamentLobby(
        lobbyId = lobbyId,
        setCodes = setCodes,
        setNames = setNames,
        format = format.name,
        useJumpstart = useJumpstart,
        rules = rules.name,
        boosterCount = boosterCount,
        boosterDistribution = boosterDistribution,
        picksPerRound = picksPerRound,
        chaosBoosters = chaosBoosters,
        maxPlayers = maxPlayers,
        pickTimeSeconds = pickTimeSeconds,
        gamesPerMatch = gamesPerMatch,
        bestOf = bestOf,
        state = state.name,
        hostPlayerId = hostPlayerId?.value,
        players = players.mapKeys { it.key.value }.mapValues { (_, playerState) ->
            PersistentLobbyPlayer(
                playerId = playerState.identity.playerId.value,
                playerName = playerState.identity.playerName,
                token = playerState.identity.token,
                cardPoolNames = playerState.cardPool.map { it.name },
                jumpstartOffers = playerState.jumpstartOffers,
                jumpstartSelections = playerState.jumpstartSelections,
                jumpstartSecondOffers = playerState.jumpstartSecondOffers,
                draftNotes = playerState.draftNotes,
                draftSelections = playerState.draftSelections,
                matchDraftSelections = playerState.matchDraftSelections,
                currentPackNames = playerState.currentPack?.map { it.name },
                packQueueNames = playerState.packQueue.map { pack -> pack.map { it.name } },
                submittedDeck = playerState.submittedDeck,
                currentSpectatingGameId = playerState.identity.currentSpectatingGameId,
                isAi = playerState.identity.isAi,
                aiModelOverride = playerState.identity.aiModelOverride,
                submittedSideboard = playerState.submittedSideboard,
                printings = playerState.printings,
                supplementary = playerState.supplementary,
            )
        },
        cubeName = cube?.name,
        cubeCardNames = cube?.cards?.map { it.name }.orEmpty(),
        cubeBasicLandSetCode = cube?.basicLandSetCode,
        cubePackSize = cube?.packSize,
        cubeDealerRemainingCardNames = cubeDealerRemainingCards().map { it.name },
        cubeBoosterStyle = cube?.boosterStyle?.name,
        cubeCardRarities = cube?.rarityByName()?.mapValues { (_, rarity) -> rarity.name }.orEmpty(),
        cubePoolPlay = cubePoolPlay,
        bannedCardNames = bannedCardNames,
        includedSetProducts = includedSetProducts,
        currentPackNumber = currentPackNumber,
        draftTable = draftTable,
        unopened = unopened.mapValues { (_, cards) -> cards.map { it.name } },
        currentPickNumber = currentPickNumber,
        playerOrder = getPlayerOrderForPersistence(),
        winstonMainDeckNames = winstonMainDeck.map { it.name },
        winstonPileNames = winstonPiles.map { pile -> pile.map { it.name } },
        winstonActivePlayerIndex = winstonActivePlayerIndex,
        winstonCurrentPileIndex = winstonCurrentPileIndex,
        winstonSeenCardNames = winstonSeenCards.mapKeys { it.key.value }.mapValues { it.value.toList() },
        completedAt = completedAt,
        isPublic = isPublic,
        aiAssistEnabled = aiAssistEnabled,
        limitedCopyLimit = limitedCopyLimit,
        gameMode = gameMode.name,
        attackMode = chosenAttackMode?.name,
        randomTeams = randomTeams,
        teamAssignments = teamAssignments.mapKeys { it.key.value },
        ffaGameSessionId = ffaGameSessionId,
        ffaGamesPlayed = ffaGamesPlayed,
        playingForAnte = playingForAnte,
        freeMulligans = freeMulligans,
    )
}

/**
 * Extension to get player order for persistence (exposed from TournamentLobby).
 */
private fun TournamentLobby.getPlayerOrderForPersistence(): List<String> {
    return getPlayerOrder().map { it.value }
}

/**
 * Restores a TournamentLobby from its persistent representation.
 *
 * @param persistent The persisted lobby data
 * @param cardRegistry The card registry for resolving card names to definitions
 * @param boosterGenerator The booster generator for sealed/draft operations
 * @return A restored TournamentLobby and a list of PlayerIdentity objects to register
 */
fun restoreTournamentLobby(
    persistent: PersistentTournamentLobby,
    cardRegistry: CardRegistry,
    boosterGenerator: BoosterGenerator
): Pair<TournamentLobby, List<PlayerIdentity>> {
    val format = TournamentFormat.valueOf(persistent.format)
    val lobby = TournamentLobby(
        lobbyId = persistent.lobbyId,
        setCodes = persistent.setCodes,
        setNames = persistent.setNames,
        boosterGenerator = boosterGenerator,
        format = format,
        useJumpstart = persistent.useJumpstart,
        // A row written before the Rules axis existed carries null and has to be inferred. Its
        // deckFormat was never persisted either (a pre-existing gap), so the pack shape is all
        // there is to go on — which is exactly what the old code derived commander-ness from
        // whenever it read a restored lobby.
        rules = persistent.rules
            ?.let { runCatching { com.wingedsheep.sdk.core.GameRules.valueOf(it) }.getOrNull() }
            ?: com.wingedsheep.sdk.core.GameRules.inferred(
                commanderPackShape = format.isCommanderFormat,
                deckFormat = null,
            ),
        boosterCount = persistent.boosterCount,
        boosterDistribution = persistent.boosterDistribution,
        picksPerRound = persistent.picksPerRound,
        chaosBoosters = persistent.chaosBoosters,
        maxPlayers = persistent.maxPlayers,
        pickTimeSeconds = persistent.pickTimeSeconds,
        gamesPerMatch = persistent.gamesPerMatch,
        bestOf = persistent.bestOf,
        isPublic = persistent.isPublic,
        aiAssistEnabled = persistent.aiAssistEnabled,
        limitedCopyLimit = persistent.limitedCopyLimit,
        gameMode = runCatching { LobbyGameMode.valueOf(persistent.gameMode) }
            .getOrDefault(LobbyGameMode.TOURNAMENT),
        chosenAttackMode = persistent.attackMode
            ?.let { runCatching { com.wingedsheep.sdk.core.AttackMode.valueOf(it) }.getOrNull() },
        randomTeams = persistent.randomTeams,
        playingForAnte = persistent.playingForAnte,
        freeMulligans = persistent.freeMulligans,
    )
    lobby.bannedCardNames = persistent.bannedCardNames
    lobby.includedSetProducts = persistent.includedSetProducts
    if (persistent.cubeName != null &&
        persistent.cubeBasicLandSetCode != null &&
        persistent.cubePackSize != null
    ) {
        // Re-stamp each card as the resolver did: its cube rarity, and booster-eligible.
        val cubeCard = { name: String ->
            cardRegistry.getCard(name)?.let { card ->
                val rarity = persistent.cubeCardRarities[name]
                    ?.let { raw -> Rarity.entries.firstOrNull { it.name == raw } }
                    ?: card.metadata.rarity
                card.copy(metadata = card.metadata.copy(rarity = rarity, inBooster = true))
            }
        }
        lobby.configureCube(
            ResolvedCube(
                name = persistent.cubeName,
                cards = persistent.cubeCardNames.mapNotNull(cubeCard),
                basicLandSetCode = persistent.cubeBasicLandSetCode,
                packSize = persistent.cubePackSize,
                boosterStyle = CubeBoosterStyle.parse(persistent.cubeBoosterStyle) ?: CubeBoosterStyle.SHUFFLED,
            )
        )
        // configureCube() clears the flag (it is cube-scoped), so restore it afterwards.
        lobby.cubePoolPlay = persistent.cubePoolPlay
        if (persistent.cubeDealerRemainingCardNames.isNotEmpty()) {
            lobby.restoreCubeDealer(
                persistent.cubeDealerRemainingCardNames.mapNotNull(cubeCard)
            )
        }
    }
    // FFA in-flight state (last standings are deliberately not persisted — after a restart the
    // pod simply readies up for the next game).
    lobby.ffaGameSessionId = persistent.ffaGameSessionId
    lobby.ffaGamesPlayed = persistent.ffaGamesPlayed

    val playerIdentities = mutableListOf<PlayerIdentity>()

    // Restore players
    for ((playerIdStr, persistentPlayer) in persistent.players) {
        val playerId = EntityId(playerIdStr)
        val identity = PlayerIdentity(
            token = persistentPlayer.token,
            playerId = playerId,
            playerName = persistentPlayer.playerName,
            isAi = persistentPlayer.isAi,
            aiModelOverride = persistentPlayer.aiModelOverride
        ).also {
            // Someone who quit the draft is only here to keep the seat, and may be in another lobby.
            if (persistent.draftTable?.hasLeft(playerId) != true) it.currentLobbyId = persistent.lobbyId
            it.currentSpectatingGameId = persistentPlayer.currentSpectatingGameId
        }
        playerIdentities.add(identity)

        // Resolve card names to CardDefinitions
        val cardPool = persistentPlayer.cardPoolNames.mapNotNull { cardName ->
            cardRegistry.getCard(cardName)
        }

        // Resolve current pack for draft
        val currentPack = persistentPlayer.currentPackNames?.mapNotNull { cardName ->
            cardRegistry.getCard(cardName)
        }

        // Resolve queued packs for async draft
        val packQueue = persistentPlayer.packQueueNames.map { packNames ->
            packNames.mapNotNull { cardName -> cardRegistry.getCard(cardName) }
        }.toMutableList()

        val playerState = LobbyPlayerState(
            identity = identity,
            cardPool = cardPool,
            jumpstartOffers = persistentPlayer.jumpstartOffers,
            jumpstartSelections = persistentPlayer.jumpstartSelections,
            jumpstartSecondOffers = persistentPlayer.jumpstartSecondOffers,
            draftNotes = persistentPlayer.draftNotes,
            draftSelections = persistentPlayer.draftSelections,
            matchDraftSelections = persistentPlayer.matchDraftSelections,
            currentPack = currentPack,
            packQueue = packQueue,
            submittedDeck = persistentPlayer.submittedDeck,
            submittedSideboard = persistentPlayer.submittedSideboard,
            printings = persistentPlayer.printings,
            supplementary = persistentPlayer.supplementary,
        )
        lobby.players[playerId] = playerState
    }

    // 2HG manual team assignment — restored after players so the validity filter keeps current ids.
    lobby.setTeamAssignments(persistent.teamAssignments.mapKeys { EntityId(it.key) })

    // Restore state via internal method
    lobby.restoreFromPersistence(
        state = LobbyState.valueOf(persistent.state),
        hostPlayerId = persistent.hostPlayerId?.let { EntityId(it) },
        completedAt = persistent.completedAt
    )
    lobby.upgradeLegacyJumpstartPicks(
        persistent.players.entries.associate { (id, player) -> EntityId(id) to player.jumpstartFirstOffers }
    )

    // Restore draft state if applicable
    lobby.draftTable = persistent.draftTable
    persistent.unopened.forEach { (key, names) ->
        lobby.unopened[key] = names.mapNotNull { cardRegistry.getCard(it) }
    }
    lobby.restoreDraftState(
        currentPackNumber = persistent.currentPackNumber,
        currentPickNumber = persistent.currentPickNumber,
        playerOrder = persistent.playerOrder.map { EntityId(it) }
    )

    // Restore Winston Draft state if applicable
    if (persistent.format == "WINSTON_DRAFT" && persistent.winstonMainDeckNames.isNotEmpty()) {
        val mainDeck = persistent.winstonMainDeckNames.mapNotNull { cardRegistry.getCard(it) }
        val piles = persistent.winstonPileNames.map { pileNames ->
            pileNames.mapNotNull { cardRegistry.getCard(it) }
        }
        lobby.restoreWinstonDraftState(
            mainDeck = mainDeck,
            piles = piles,
            activePlayerIndex = persistent.winstonActivePlayerIndex,
            currentPileIndex = persistent.winstonCurrentPileIndex,
            seenCards = persistent.winstonSeenCardNames.mapKeys { EntityId(it.key) }.mapValues { it.value.toMutableSet() }
        )
    }

    return lobby to playerIdentities
}

// ============================================================================
// SealedSession Conversion (Legacy 2-player format)
// ============================================================================

/**
 * Converts a SealedSession to its persistent representation.
 */
fun SealedSession.toPersistent(): PersistentSealedSession {
    return PersistentSealedSession(
        sessionId = sessionId,
        setCodes = setCodes,
        setNames = setNames,
        state = state.name,
        players = players.mapKeys { it.key.value }.mapValues { (_, playerState) ->
            PersistentSealedPlayer(
                playerId = playerState.session.playerId.value,
                playerName = playerState.session.playerName,
                cardPoolNames = playerState.cardPool.map { it.name },
                submittedDeck = playerState.submittedDeck,
                submittedSideboard = playerState.submittedSideboard
            )
        }
    )
}

// ============================================================================
// TournamentManager Conversion
// ============================================================================

/**
 * Converts a TournamentManager to its persistent representation.
 */
fun TournamentManager.toPersistent(lobbyId: String): PersistentTournament {
    return PersistentTournament(
        lobbyId = lobbyId,
        standings = getStandingsForPersistence().mapKeys { it.key.value }.mapValues { (_, standing) ->
            PersistentStanding(
                playerId = standing.playerId.value,
                playerName = standing.playerName,
                wins = standing.wins,
                losses = standing.losses,
                draws = standing.draws,
                gamesWon = standing.gamesWon,
                gamesLost = standing.gamesLost,
                gamesDrawn = standing.gamesDrawn,
                lifeDifferential = standing.lifeDifferential,
                forfeitWins = standing.forfeitWins,
                forfeitLosses = standing.forfeitLosses,
            )
        },
        rounds = getRoundsForPersistence().map { round ->
            PersistentRound(
                roundNumber = round.roundNumber,
                matches = round.matches.map { match ->
                    PersistentMatch(
                        player1Id = match.player1Id.value,
                        player2Id = match.player2Id?.value,
                        gameSessionId = match.gameSessionId,
                        winnerId = match.winnerId?.value,
                        isDraw = match.isDraw,
                        isComplete = match.isComplete,
                        player1GameWins = match.player1GameWins,
                        player2GameWins = match.player2GameWins,
                        isSimulated = match.isSimulated,
                        gamesDrawn = match.gamesDrawn,
                        completedGameSessionIds = match.completedGameSessionIds.toList(),
                        playDrawChooserId = match.playDrawChooserId?.value,
                        lastGameWinnerId = match.lastGameWinnerId?.value,
                        currentStarterId = match.currentStarterId?.value,
                        nextStarterId = match.nextStarterId?.value,
                        matchDecks = match.matchDecks.mapKeys { it.key.value },
                        sideboardReady = match.sideboardReady.map { it.value },
                    )
                }
            )
        },
        currentRoundIndex = getCurrentRoundIndexForPersistence(),
        totalRounds = totalRounds,
        gamesPerMatch = getGamesPerMatchForPersistence(),
        playerIds = playerIds.map { it.value },
        bestOf = bestOf,
    )
}

/**
 * Restores a TournamentManager from its persistent representation.
 *
 * @param persistent The persisted tournament data
 * @return A restored TournamentManager
 */
fun restoreTournamentManager(persistent: PersistentTournament): TournamentManager {
    // Reconstruct player list from standings (preserving order from playerIds)
    val players = persistent.playerIds.map { playerIdStr ->
        val standing = persistent.standings[playerIdStr]
            ?: throw IllegalStateException("Standing not found for player $playerIdStr")
        EntityId(playerIdStr) to standing.playerName
    }

    val tournament = TournamentManager(
        lobbyId = persistent.lobbyId,
        players = players,
        gamesPerMatch = persistent.gamesPerMatch,
        bestOf = persistent.bestOf,
    )

    // Convert persistent rounds back to TournamentRounds
    val rounds = persistent.rounds.map { persistentRound ->
        TournamentRound(
            roundNumber = persistentRound.roundNumber,
            matches = persistentRound.matches.map { persistentMatch ->
                TournamentMatch(
                    player1Id = EntityId(persistentMatch.player1Id),
                    player2Id = persistentMatch.player2Id?.let { EntityId(it) },
                    gameSessionId = persistentMatch.gameSessionId,
                    winnerId = persistentMatch.winnerId?.let { EntityId(it) },
                    isDraw = persistentMatch.isDraw,
                    isComplete = persistentMatch.isComplete,
                    player1GameWins = persistentMatch.player1GameWins,
                    player2GameWins = persistentMatch.player2GameWins,
                    isSimulated = persistentMatch.isSimulated,
                    gamesDrawn = persistentMatch.gamesDrawn,
                    completedGameSessionIds = persistentMatch.completedGameSessionIds.toMutableList(),
                    playDrawChooserId = persistentMatch.playDrawChooserId?.let { EntityId(it) },
                    lastGameWinnerId = persistentMatch.lastGameWinnerId?.let { EntityId(it) },
                    currentStarterId = persistentMatch.currentStarterId?.let { EntityId(it) },
                    nextStarterId = persistentMatch.nextStarterId?.let { EntityId(it) },
                    matchDecks = persistentMatch.matchDecks.mapKeys { EntityId(it.key) }.toMutableMap(),
                    sideboardReady = persistentMatch.sideboardReady.mapTo(mutableSetOf()) { EntityId(it) },
                )
            }
        )
    }

    // Convert persistent standings back to PlayerStandings
    val standings = persistent.standings.mapKeys { EntityId(it.key) }.mapValues { (_, persistentStanding) ->
        PlayerStanding(
            playerId = EntityId(persistentStanding.playerId),
            playerName = persistentStanding.playerName,
            wins = persistentStanding.wins,
            losses = persistentStanding.losses,
            draws = persistentStanding.draws,
            gamesWon = persistentStanding.gamesWon,
            gamesLost = persistentStanding.gamesLost,
            gamesDrawn = persistentStanding.gamesDrawn,
            lifeDifferential = persistentStanding.lifeDifferential,
            forfeitWins = persistentStanding.forfeitWins,
            forfeitLosses = persistentStanding.forfeitLosses,
        )
    }

    // Restore internal state
    tournament.restoreFromPersistence(
        rounds = rounds,
        standings = standings,
        currentRoundIndex = persistent.currentRoundIndex
    )

    return tournament
}
