package com.wingedsheep.engine.mechanics.combat.rules

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.CombatStaticScan
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.SuppressLandwalkForGroup

/**
 * Single source of truth for landwalk between one attacker and one blocker: which landwalk keywords
 * stop the block ([activeLandwalks]), and which are being ignored for it ([suppressedLandwalks]) —
 * for every blocker by a [SuppressLandwalkForGroup] static ("Creatures with swampwalk can be blocked
 * as though they didn't have swampwalk", Quagmire / Ur-Drago), or for this one by a
 * [com.wingedsheep.sdk.scripting.CanBlockAsThough] permission ("Enchanted creature … can block
 * creatures with landwalk abilities as though they didn't have those abilities", Street Savvy).
 *
 * Reads the board through [CombatStaticScan], like the other statics enforced at declaration:
 * live statics on battlefield permanents (not face down per CR 708.2, not ability-stripped, text
 * changes applied, conditions evaluated, Room faces honoured) plus runtime grants still in force,
 * each matched against the attacker with its holder as predicate source. The blocker's permissions come
 * from [BlockAsThough], which reads them the same way.
 *
 * Read by the engine's [LandwalkRule] and [CantBeBlockedIfDefenderControlsRule], and through them by
 * the AI's combat math, so the blockers the AI predicts agree with the ones the engine allows.
 */
object LandwalkSuppression {

    /** The landwalks that name a land type: that type, and whether the land must also be snow. */
    private val typedLandwalks: Map<Keyword, Pair<Subtype, Boolean>> = mapOf(
        Keyword.SNOW_PLAINSWALK to (Subtype.PLAINS to true),
        Keyword.SNOW_ISLANDWALK to (Subtype.ISLAND to true),
        Keyword.SNOW_SWAMPWALK to (Subtype.SWAMP to true),
        Keyword.SNOW_MOUNTAINWALK to (Subtype.MOUNTAIN to true),
        Keyword.SNOW_FORESTWALK to (Subtype.FOREST to true),
        Keyword.FORESTWALK to (Subtype.FOREST to false),
        Keyword.SWAMPWALK to (Subtype.SWAMP to false),
        Keyword.ISLANDWALK to (Subtype.ISLAND to false),
        Keyword.MOUNTAINWALK to (Subtype.MOUNTAIN to false),
        Keyword.PLAINSWALK to (Subtype.PLAINS to false),
        Keyword.DESERTWALK to (Subtype.DESERT to false)
    )

    /**
     * The landwalk keywords of [attackerId] that stop blocks against [defendingPlayer] (CR 702.14c): that
     * player controls a land of the kind each one names. Read off the projection, so a land that became
     * a Swamp or legendary counts.
     */
    fun activeLandwalks(projected: ProjectedState, attackerId: EntityId, defendingPlayer: EntityId): List<Keyword> {
        val walks = Keyword.LANDWALK.filter { projected.hasKeyword(attackerId, it) }
        if (walks.isEmpty()) return emptyList()
        val lands = projected.getBattlefieldControlledBy(defendingPlayer).filter { projected.hasType(it, "LAND") }
        return walks.filter { walk -> lands.any { land -> names(projected, walk, land) } }
    }

    private fun names(projected: ProjectedState, walk: Keyword, land: EntityId): Boolean = when (walk) {
        Keyword.NONBASIC_LANDWALK -> !projected.hasType(land, "BASIC")
        Keyword.LEGENDARY_LANDWALK -> projected.isLegendary(land)
        else -> typedLandwalks[walk]?.let { (type, snow) ->
            projected.hasSubtype(land, type.value) && (!snow || projected.isSnow(land))
        } ?: false
    }

    /** The landwalk keywords [blockerId] can block [attackerId] as though it didn't have. */
    fun suppressedLandwalks(
        state: GameState,
        attackerId: EntityId,
        blockerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): Set<Keyword> {
        val suppressed = mutableSetOf<Keyword>()
        suppressed += BlockAsThough.attackerCountsAsLacking(state, attackerId, blockerId, cardRegistry, predicateEvaluator)
        val entries = CombatStaticScan.collect(state, cardRegistry, predicateEvaluator) { it as? SuppressLandwalkForGroup }
        for (entry in entries) {
            if (suppressed.containsAll(entry.ability.landwalks)) continue
            if (CombatStaticScan.covers(state, predicateEvaluator, entry.holder, entry.controller, entry.ability.filter, attackerId)) {
                suppressed += entry.ability.landwalks
            }
        }
        return suppressed
    }
}
