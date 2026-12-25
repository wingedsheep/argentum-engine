package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.mechanics.mana.ManaSolution
import com.wingedsheep.engine.mechanics.mana.ManaUnit
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent

/**
 * Float what the sources tapped for [solution] made beyond the cost it paid: the second mana of a
 * two-mana land, an Aura's unused bonus. Mana from a restricted ability keeps its restriction, so
 * paying can't launder it into unrestricted mana. [beforeTaps] is the state before the sources were
 * tapped, where each one still exists with its types.
 */
internal fun ManaPoolComponent.withUnspentMana(solution: ManaSolution, beforeTaps: GameState): ManaPoolComponent {
    var pool = this
    for (entry in solution.remainingBonusMana) {
        // Colorless excess (e.g. Sol Ring's unused second {C}) floats as colorless.
        val color = if (entry.colorless) null else entry.color
        pool = when {
            entry.restriction != null -> pool.addRestricted(color, entry.amount, entry.restriction)
            color == null -> pool.addColorless(entry.amount)
            else -> pool.add(color, entry.amount)
        }
        // Mana from a snow source floats as snow mana (CR 107.4h).
        if (entry.snow) pool = pool.markSnow(color, entry.amount)
        if (!entry.countsTowardSpent && entry.sourceId != null) {
            val tag = ManaProvenanceTracker.sourceTag(beforeTaps, entry.sourceId)
            pool = if (entry.restriction == null) pool.copy(manaUnits = pool.manaUnits + List(entry.amount) { ManaUnit(color, tag) })
            else pool.withRestrictedProvenance(tag, entry.amount)
        }
    }
    return pool
}
