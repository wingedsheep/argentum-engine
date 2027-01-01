package com.wingedsheep.engine.mechanics.sba.creature

import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.handlers.effects.ZoneMovementUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.sba.SbaOrder
import com.wingedsheep.engine.mechanics.sba.SbaZoneMovementHelper
import com.wingedsheep.engine.mechanics.sba.StateBasedActionCheck
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword

/**
 * 704.5g - A creature that's been dealt lethal damage is destroyed. "Lethal" is judged against
 *   [com.wingedsheep.engine.mechanics.layers.ProjectedState.lethalDamageThreshold] — toughness, or
 *   power for a creature under a lethal-damage-by-power rule modification.
 * 704.5h - A creature that's been dealt damage by a source with deathtouch is destroyed.
 * Note: Indestructible creatures are not destroyed by lethal damage (Rule 702.12b).
 * Creatures with regeneration shields are regenerated instead of destroyed; umbra armor
 * (CR 702.89a) spends an Aura instead, and a printed "would be destroyed, instead …"
 * ([com.wingedsheep.sdk.scripting.ReplaceDestructionWith]) does what it says instead.
 */
class LethalDamageCheck(private val zones: ZoneTransitionService) : StateBasedActionCheck {
    override val name = "704.5g/h Lethal Damage"
    override val order = SbaOrder.LETHAL_DAMAGE

    override fun check(state: GameState): ExecutionResult = check(state, state)

    override fun check(state: GameState, passStartState: GameState): ExecutionResult {
        if (!state.anyEntityHas<DamageComponent>()) return ExecutionResult.success(state)
        var newState = state
        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        // CR 704.3: state-based actions are checked, then all applicable ones are performed
        // simultaneously as a single event. The lethal-damage DETERMINATION must therefore be
        // made against a single projection taken from the original `state` before any creature
        // is moved — never re-projected off the progressively-mutated `newState`, which would
        // make the result depend on battlefield iteration order (e.g. an anti-lord giving
        // other creatures -2/-2 leaving before the small creature it was keeping lethal).
        // Mutation (regeneration / remove-damage shields / graveyard moves) still flows through
        // `newState`. Mirrors ZeroToughnessCheck.
        val projected = state.projectedState

        for (entityId in state.getBattlefield()) {
            val container = state.getEntity(entityId) ?: continue
            val cardComponent = container.get<CardComponent>() ?: continue
            val damageComponent = container.get<DamageComponent>() ?: continue

            if (!projected.isCreature(entityId)) continue

            if (projected.hasKeyword(entityId, Keyword.INDESTRUCTIBLE)) continue

            // Toughness, or power under a Zilortha-style rule modification (CR 120.6).
            val threshold = projected.lethalDamageThreshold(entityId)
            val hasLethalDamage = damageComponent.amount >= threshold &&
                (!projected.hasKeyword(entityId, AbilityFlag.LETHAL_DAMAGE_FROM_SINGLE_SOURCE) ||
                    damageComponent.mostFromOneSource() >= threshold)
            // CR 704.5h — destroyed if dealt damage by a deathtouch source, regardless of the
            // form that damage took. `deathtouchDamageReceived` is only ever set when a deathtouch
            // source actually dealt nonzero damage (marked, or as wither -1/-1 counters), so no
            // separate `amount > 0` guard is needed — and requiring marked `amount > 0` would
            // wrongly spare a creature whose deathtouch damage arrived as wither counters (which
            // are not marked damage, CR 702.80a).
            val hasDeathtouch = damageComponent.deathtouchDamageReceived

            if (hasLethalDamage || hasDeathtouch) {
                // Regeneration — a shield, or a static "would be destroyed, regenerate it" read
                // off `passStartState` (every destruction in this pass is simultaneous, CR 704.3).
                val regenResult =
                    ZoneMovementUtils.applyRegeneration(newState, entityId, zones.predicateEvaluator, passStartState)
                if (regenResult != null) {
                    newState = regenResult.newState
                    events.addAll(regenResult.events)
                    continue
                }

                // Check for remove-damage destruction shields (Pyramids). Its second mode
                // replaces "would be destroyed" with "remove all damage marked on it" — the
                // SBA destruction here is exactly that destruction, so the shield must fire
                // (an animated land taking lethal combat damage is the wording's intent).
                val (damageShieldState, wasShielded) = ZoneMovementUtils.applyRemoveDamageShields(newState, entityId)
                if (wasShielded) {
                    val shieldResult = ZoneMovementUtils.applyRemoveDamageReplacement(damageShieldState, entityId)
                    newState = shieldResult.newState
                    events.addAll(shieldResult.events)
                    continue
                }

                // Umbra armor (CR 702.89a). Which Auras shield this creature is read off
                // `passStartState`: every destruction in this pass is simultaneous (CR 704.3).
                val umbraAura = ZoneMovementUtils.findUmbraArmorAura(newState, entityId, passStartState)
                if (umbraAura != null) {
                    val umbraResult = ZoneMovementUtils.applyUmbraArmor(zones, newState, entityId, umbraAura, lookupState = passStartState)
                    newState = umbraResult.newState
                    events.addAll(umbraResult.events)
                    continue
                }

                // "If <it> would be destroyed, instead …" (Crackling Emergence: "whether the
                // enchanted land would be destroyed due to lethal damage or any other reason").
                // The rest of the replacement is queued and runs before the next SBA pass.
                val replacement = ZoneMovementUtils.findDestructionReplacement(passStartState, entityId, zones.predicateEvaluator)
                if (replacement != null) {
                    newState = ZoneMovementUtils.applyDestructionReplacement(newState, entityId, replacement)
                    continue
                }

                // `passStartState` — not `newState` — decides which battlefield permanents can
                // replace this death. Everything this SBA pass performs is one simultaneous event
                // (CR 704.3), so a "would die → exile it instead" shield dying in the same batch
                // still shields the rest (CR 614.1). Reading the mutated state instead would let
                // battlefield iteration order decide it: a Head of the Hunt that traded with the
                // creatures it was meant to exile happened to be moved first, so they died.
                val result = SbaZoneMovementHelper.putCreatureInGraveyard(
                    zones,
                    newState, entityId, cardComponent, "lethal damage", passStartState
                )
                newState = result.newState
                events.addAll(result.events)
            }
        }

        return ExecutionResult.success(deathtouchChecked(newState), events)
    }

    /**
     * Deathtouch damage destroys a creature only at the first check after it was dealt (CR 704.5h:
     * "since the last time state-based actions were checked"). One that survived it, by being
     * indestructible, is safe from it when it stops being that. Marked damage stays (CR 704.5g).
     */
    private fun deathtouchChecked(state: GameState): GameState = state.getBattlefield().fold(state) { checked, id ->
        val damage = checked.getEntity(id)?.get<DamageComponent>()?.takeIf { it.deathtouchDamageReceived } ?: return@fold checked
        checked.updateEntity(id) {
            if (damage.amount == 0) it.without<DamageComponent>() else it.with(damage.copy(deathtouchDamageReceived = false))
        }
    }
}
