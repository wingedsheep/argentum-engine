package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.StoredDie
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ModifyDieRoll
import com.wingedsheep.sdk.scripting.effects.RollDiceEffect
import kotlinx.serialization.Serializable

/** A simultaneous roll. Rerolling selected stored results groups them by die kind. */
@Serializable
data class RollGroup(
    val player: EntityId,
    val count: Int,
    val sides: Int,
    val replace: List<Int> = emptyList(),
)

@Serializable
data class RolledDie(val natural: Int, val result: Int, val ignored: Boolean = false)

@Serializable
enum class DiceStep { STORED, DRAW, ORDER, IGNORE, REROLL, ADJUST, FINISH }

@Serializable
data class DieChange(val source: EntityId, val ability: ModifyDieRoll, val used: Set<Int> = emptySet())

/** A server-authored option. Only the option index crosses the wire. */
@Serializable
data class DieChoice(
    val label: String,
    val die: Int? = null,
    val change: Int? = null,
    val delta: Int = 0,
)

/**
 * Immutable cursor for a roll instruction. Neither a half-selected set of rerolls nor an
 * ignored result is reported to watchers. Totals survive a later player's decision.
 */
@Serializable
data class DiceRollContinuation(
    val effect: RollDiceEffect,
    val context: EffectContext,
    val groups: List<RollGroup>,
    val modifier: Int,
    val planarAction: Boolean = false,
    /** An activation awaiting the value of X rolled while paying its cost (CR 602.2). */
    val activationOnStack: EntityId? = null,
    val step: DiceStep = DiceStep.DRAW,
    val dice: List<RolledDie> = emptyList(),
    /** A null chooser means ignore the lowest. The roller breaks ties (CR 706.6). */
    val ignoring: List<EntityId?> = emptyList(),
    val unordered: List<EntityId?> = emptyList(),
    val changes: List<DieChange> = emptyList(),
    val selected: Set<Int> = emptySet(),
    val reroller: Int? = null,
    val kept: Map<EntityId, List<Int>> = emptyMap(),
    val stored: List<StoredDie> = emptyList(),
    val choices: List<DieChoice> = emptyList(),
) : AnswerContinuation
