package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.sdk.model.EntityId

/** Freeze option order at prompt time. Players retain their identities throughout the game. */
internal fun playerPairs(players: List<EntityId>): List<List<EntityId>> =
    players.flatMapIndexed { i, first -> players.drop(i + 1).map { second -> listOf(first, second) } }

internal fun List<EntityId>.playerChoice() = ChoiceValue.EntitiesChoice(associateWith { 0L })
