package com.wingedsheep.engine.handlers.effects.permanent.abilities

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.event.GrantedReplacementEffect
import com.wingedsheep.engine.event.concernsHolderAlone
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.captureCopiableSnapshot
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.GrantReplacementEffectEffect
import kotlin.reflect.KClass

/**
 * Executor for [GrantReplacementEffectEffect].
 * "<permanent> gains '<replacement effect>' until end of turn"
 *
 * Records the replacement into [GameState.grantedReplacementEffects], anchored to the target
 * permanent and tagged with its controller. The zone-change redirect read path
 * ([com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.checkZoneChangeRedirect]) consults
 * granted [com.wingedsheep.sdk.scripting.RedirectZoneChange] entries alongside permanents'
 * printed replacement effects. Mirrors [GrantStaticAbilityExecutor].
 *
 * A granted [EntersAsCopy] whose [EntersAsCopy.copyOf] names this resolution's object (Mystic
 * Reflection's "the chosen creature") is bound here: the reference becomes the
 * [EffectTarget.SpecificEntity] it resolved to, and that object's copiable values are captured on the
 * grant as its last-known information (see [GrantedReplacementEffect.referenceSnapshot]).
 */
class GrantReplacementEffectExecutor(
    private val cardRegistry: CardRegistry,
    private val amounts: com.wingedsheep.engine.handlers.DynamicAmountEvaluator,
) : EffectExecutor<GrantReplacementEffectEffect> {

    override val effectType: KClass<GrantReplacementEffectEffect> =
        GrantReplacementEffectEffect::class

    override fun execute(
        state: GameState,
        effect: GrantReplacementEffectEffect,
        context: EffectContext
    ): EffectResult {
        // A floating rider granted by its own source ("when this creature enters, each token that
        // would be created under an opponent's control this turn is created under your control
        // instead" — Crafty Cutpurse) doesn't need the source to still exist: it is read through its
        // controllerId + filter alone, so a source that died in response (a new object, CR 400.7,
        // or a token that ceased to exist) still leaves the rider in force. Only a self-scoped grant
        // is an ability of the object itself and lapses with it.
        val floatingFromSource = effect.target == EffectTarget.Self && !effect.replacement.concernsHolderAlone()
        val targetId = context.resolveTarget(effect.target)
            ?: context.sourceId?.takeIf { floatingFromSource }
            ?: return EffectResult.error(state, "No valid target for replacement effect grant")

        val targetContainer = state.getEntity(targetId)
        if (targetContainer == null && !floatingFromSource) {
            return EffectResult.error(state, "Target no longer exists")
        }
        if (targetContainer != null && targetContainer.get<CardComponent>() == null) {
            return EffectResult.error(state, "Target is not a card")
        }

        // A permanent spell on the stack gaining a self-scoped "enters with counters" replacement
        // (Bloodlord of Vaasgoth: "whenever you cast a Vampire creature spell, it gains bloodthirst
        // 3"): the grant is recorded on the spell itself and applied as the permanent it becomes
        // enters (CR 400.7a), with its condition judged then — see
        // [SpellOnStackComponent.entryReplacementGrants]. Kept off GameState.grantedReplacementEffects,
        // whose entries are dropped when their holder changes zones (CR 400.7).
        val spellOnStack = targetContainer?.get<SpellOnStackComponent>()
        if (spellOnStack != null && targetId in state.stack && (targetId != context.sourceId ||
                effect.target == EffectTarget.TriggeringEntity)
        ) {
            // Snapshot a value produced by this resolution before the pipeline goes out of scope.
            val grant = when (val entry = effect.replacement) {
                is com.wingedsheep.sdk.scripting.EntersWithDynamicCounters -> EntersWithCounters(
                    counterType = entry.counterType,
                    count = amounts.evaluate(state, entry.count, context),
                    selfOnly = true,
                )
                else -> if (isSelfEntryReplacement(entry)) entry else null
            }
            if (grant == null) return EffectResult.success(state)
            val newState = state.updateEntity(targetId) { c ->
                c.with(spellOnStack.copy(entryReplacementGrants = spellOnStack.entryReplacementGrants + grant))
            }
            return EffectResult.success(newState)
        }

        val onBattlefield = state.getBattlefield().contains(targetId)
        // A resolving instant/sorcery (its `EffectTarget.Self` is the spell on the stack, not a
        // battlefield permanent) may grant a *floating, controller-scoped* global replacement —
        // Malicious Eclipse's "if a creature an opponent controls would die this turn, exile it
        // instead". The zone-change redirect read path uses only the grant's controllerId + the
        // replacement's filter for such a floating rider (only a `selfOnly` grant reads its
        // entityId), so anchoring to the caster is sufficient and the grant persists after the
        // spell leaves. A grant aimed at a permanent that has left the
        // battlefield is still meaningless, so only the source-spell case is allowed off-battlefield.
        if (!onBattlefield && targetId != context.sourceId) {
            return EffectResult.error(state, "Target is not on the battlefield")
        }

        val controllerId = if (onBattlefield && !effect.yours) {
            state.projectedState.getController(targetId)
                ?: targetContainer?.get<ControllerComponent>()?.playerId ?: context.controllerId
        } else {
            context.controllerId
        }

        var replacement = effect.replacement
        var referenceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null
        val copyOf = (replacement as? EntersAsCopy)?.copyOf
        if (copyOf != null && copyOf !is EffectTarget.SpecificEntity) {
            val referenceId = context.resolveTarget(copyOf)
                ?: return EffectResult.error(state, "No object for the granted copy effect to copy")
            replacement = (replacement as EntersAsCopy).copy(copyOf = EffectTarget.SpecificEntity(referenceId))
            referenceSnapshot = captureCopiableSnapshot(state, referenceId, cardRegistry)
        }

        val grant = GrantedReplacementEffect(
            entityId = targetId,
            controllerId = controllerId,
            replacement = replacement,
            duration = effect.duration,
            referenceSnapshot = referenceSnapshot,
            holderRef = state.objectRef(targetId),
        )

        val newState = state.copy(
            grantedReplacementEffects = state.grantedReplacementEffects + grant
        )

        return EffectResult.success(newState)
    }

    /**
     * A self-scoped "this enters with counters" replacement — the only kind a spell carries into
     * play. A non-self one granted while resolving is the floating global rider handled below.
     */
    private fun isSelfEntryReplacement(replacement: com.wingedsheep.sdk.scripting.ReplacementEffect): Boolean =
        replacement is com.wingedsheep.sdk.scripting.EntersWithDevour ||
            replacement is EntersWithCounters && replacement.selfOnly && !replacement.otherOnly
}
