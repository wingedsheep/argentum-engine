package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.CardEntityFactory
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.copy.CopyExceptionApplier
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CopyCardIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [CopyCardIntoCollectionEffect].
 *
 * Resolves the source card, clones its copiable characteristics onto a brand-new entity, and
 * places that copy in the source card's current zone under the effect's controller — exactly
 * what Rule 707.12 requires of "cast a copy of a card" effects ("the copy is created in the
 * same zone the object is in") — or, for a card only last-known information names, in the graveyard
 * it was enchanted in (see [departedHost]). The copy's id is published to the pipeline collection named by
 * [CopyCardIntoCollectionEffect.storeAs] so a downstream
 * [com.wingedsheep.engine.handlers.effects.library.CastFromCollectionWithoutPayingCostExecutor]
 * can cast it.
 *
 * The copy carries a [CopyOfComponent] with no pre-copy snapshot (`originalCardComponent = null`),
 * marking it a stack-style copy: when cast, [com.wingedsheep.engine.mechanics.stack.StackResolver]
 * turns a resolving permanent copy into a token and makes an instant/sorcery copy cease to exist
 * (Rule 707.10). A copy that is never cast is swept up by the Rule 707.10a state-based action
 * ([com.wingedsheep.engine.mechanics.sba.zone.PhantomCardCopiesCheck]).
 *
 * No source / source isn't a card / source isn't in a zone → no-op with an empty collection,
 * mirroring the gather/select primitives so the chain degrades gracefully.
 */
class CopyCardIntoCollectionExecutor(private val cardRegistry: CardRegistry) : EffectExecutor<CopyCardIntoCollectionEffect> {

    override val effectType: KClass<CopyCardIntoCollectionEffect> =
        CopyCardIntoCollectionEffect::class

    override fun execute(
        state: GameState,
        effect: CopyCardIntoCollectionEffect,
        context: EffectContext,
    ): EffectResult {
        val emptyResult = EffectResult.success(state).copy(
            updatedCollections = mapOf(effect.storeAs to emptyList())
        )

        val controllerId = context.controllerId
        val source: ComponentContainer
        val copyZone: ZoneKey
        val choice = effect.namedBy
        if (choice != null) {
            // CR 707.13 uses the named Oracle entry, even if neither deck contains that card.
            val name = context.pipeline.chosenValues[choice] ?: return emptyResult
            val definition = cardRegistry.getCard(name) ?: return emptyResult
            source = CardEntityFactory.create(definition, ownerId = controllerId)
            copyZone = ZoneKey(controllerId, Zone.SIDEBOARD)
        } else {
            val present = context.resolveTarget(effect.source, state)
            val sourceId = present ?: departedHost(effect.source, state, context) ?: return emptyResult
            source = state.getEntity(sourceId) ?: return emptyResult
            val currentZone = findEntityZone(state, sourceId) ?: return emptyResult
            // A card the departed Aura enchanted is copied as it last was: in a graveyard, not in the
            // hand or library it may have reached since (CR 608.2h, 707.12).
            copyZone = if (present == null && currentZone.zoneType != Zone.BATTLEFIELD) {
                ZoneKey(controllerId, Zone.GRAVEYARD)
            } else currentZone.copyZoneFor(controllerId)
        }
        val sourceCard = source.get<CardComponent>() ?: return emptyResult

        // Clone the copiable characteristics (Rule 707.2). The new copy is owned and controlled
        // by the player casting it, even if created in another player's hand.
        val copyCard = sourceCard.copy(ownerId = controllerId)
        val container = CopyExceptionApplier.withKeywordComponents(ComponentContainer.of(
            copyCard,
            OwnerComponent(controllerId),
            ControllerComponent(controllerId),
            CopyOfComponent(
                originalCardDefinitionId = sourceCard.cardDefinitionId,
                copiedCardDefinitionId = sourceCard.cardDefinitionId,
            ),
        ), source, CopyExceptions.None)

        val (copyId, stateWithId) = state.newEntity()
        val newState = stateWithId
            .withEntity(copyId, container)
            .addToZone(copyZone, copyId)

        return EffectResult.success(newState).copy(
            updatedCollections = mapOf(effect.storeAs to listOf(copyId))
        )
    }

    /**
     * "Copy the enchanted card" once the Aura has itself left the battlefield: the card it was last
     * attached to is copied even if that card has changed zones since (CR 608.2h; Spellweaver Volute
     * ruling, 2007-05-01). Only the copy reads it this way — an instruction that moves the enchanted
     * card still can't find it.
     */
    private fun departedHost(
        source: EffectTarget,
        state: GameState,
        context: EffectContext
    ): EntityId? = when (source) {
        EffectTarget.EnchantedPermanent, EffectTarget.EnchantedCreature ->
            TargetResolutionUtils.lastKnownHostRef(context, state)?.entityId
        else -> null
    }

    private fun findEntityZone(state: GameState, entityId: EntityId): ZoneKey? {
        for ((zoneKey, entities) in state.zones) {
            if (entityId in entities) return zoneKey
        }
        return null
    }
}

/** A copy made in a hand stays in that particular hand until cast (Reversal of Fortune).
 * This matters for permissions such as fuse that apply only in the caster's own hand. */
internal fun ZoneKey.copyZoneFor(caster: EntityId): ZoneKey =
    if (zoneType == Zone.HAND) this else ZoneKey(caster, zoneType)
