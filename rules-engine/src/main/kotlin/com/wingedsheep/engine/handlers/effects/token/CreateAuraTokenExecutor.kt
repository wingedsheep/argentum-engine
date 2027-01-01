package com.wingedsheep.engine.handlers.effects.token

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.EnterTappedReplacements
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.predicates.EnchantRestriction
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateAuraTokenEffect
import kotlin.reflect.KClass

/**
 * Creates a named Aura token attached to the target object — a Role (Cursed Role, Wicked Role) or
 * any other predefined Aura token (Fallout's Settlement).
 *
 * CR 303.4i: an Aura token whose object is undefined (an "up to one target" left unchosen) or that
 * it can't legally enchant isn't created at all. Legality is the Aura's own enchant restriction plus
 * protection, read by [EnchantRestriction.couldAttach] against the token as it would exist.
 *
 * Role replacement (CR 303.7a): when the new token is a Role and the object already has a Role
 * controlled by the same player, the existing Role is put into the graveyard as the new one enters.
 */
class CreateAuraTokenExecutor(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val staticAbilityHandler: StaticAbilityHandler? = null
) : EffectExecutor<CreateAuraTokenEffect> {

    override val effectType: KClass<CreateAuraTokenEffect> = CreateAuraTokenEffect::class

    override fun execute(
        state: GameState,
        effect: CreateAuraTokenEffect,
        context: EffectContext
    ): EffectResult {
        val cardDef = cardRegistry.getCard(effect.tokenName)
            ?: return EffectResult.error(state, "No CardDefinition registered for Aura token '${effect.tokenName}'")

        // No object to attach to: the token isn't created (CR 303.4i).
        val hostId = context.resolveTarget(effect.target, state)
            ?.takeIf { it in state.getBattlefield() || it in state.activePlayers }
            ?: return EffectResult.success(state)

        // "Created under your control instead" (Crafty Cutpurse) before any other token
        // replacement; the Role's "you control" checks below then read the new controller.
        val tokenControllerId = when (val redirect = TokenCreationReplacementHelper.redirectController(
            state, context.controllerId,
            CardComponent(
                cardDefinitionId = effect.tokenName,
                name = effect.tokenName,
                manaCost = ManaCost.ZERO,
                typeLine = cardDef.typeLine,
                baseKeywords = cardDef.keywords,
                colors = cardDef.colorIdentityOverride ?: cardDef.colors,
                ownerId = context.controllerId,
            ),
            context, effect, zones.predicateEvaluator
        )) {
            is TokenControllerRedirect.Resolved -> redirect.controllerId
            is TokenControllerRedirect.Ask -> return redirect.result
        }
        val tokenComponent = CardComponent(
            cardDefinitionId = effect.tokenName,
            name = effect.tokenName,
            manaCost = ManaCost.ZERO,
            typeLine = cardDef.typeLine,
            oracleText = cardDef.oracleText,
            baseKeywords = cardDef.keywords,
            colors = cardDef.colorIdentityOverride ?: cardDef.colors,
            ownerId = tokenControllerId,
            imageUri = cardDef.metadata.imageUri
        )

        // The would-be token, judged off the battlefield: an object it can't legally enchant means
        // no token at all (CR 303.4i), so the unchanged state is returned.
        val (tokenId, stateWithId) = state.newEntity()
        val probe = stateWithId.withEntity(tokenId, ComponentContainer.of(tokenComponent, ControllerComponent(tokenControllerId)))
        val legal = EnchantRestriction.couldAttach(
            probe, probe.projectedState, zones.predicateEvaluator, cardRegistry,
            tokenId, tokenComponent, hostId, tokenControllerId
        )
        if (!legal) return EffectResult.success(state)

        // "If one or more tokens would be created under your control, that many … are created
        // instead" (Holo-Engineer): the substitutes aren't Auras, so they enter unattached and no
        // existing Role is displaced (CR 303.7a only answers a Role actually entering).
        val board = TokenEntryGroups.boardBefore(state, context)
        val count = TokenCreationReplacementHelper.applyCountReplacements(
            board, tokenControllerId, 1, tokenComponent, zones.predicateEvaluator
        )
        TokenCreationReplacementHelper.substituteIfReplaced(
            state, tokenComponent, tokenControllerId, count, context, effect,
            zones.predicateEvaluator, staticAbilityHandler, cardRegistry,
        )?.let { return it }

        var newState = state
        val events = mutableListOf<GameEvent>()
        // Of several Roles only the last stays: each displaces the one before it (CR 303.7a).
        repeat(GameLimits.cappedTokenCount(count, "Aura tokens")) {
            val made = createOne(newState, cardDef, tokenComponent, hostId, tokenControllerId, board, TokenEntryGroups.group(context))
            newState = made.state
            events += made.events
        }
        return EffectResult.success(newState, events)
    }

    /** Create one [tokenComponent] token attached to [hostId]. [board] is the board before the creation event. */
    private fun createOne(
        state: GameState,
        cardDef: CardDefinition,
        tokenComponent: CardComponent,
        hostId: EntityId,
        tokenControllerId: EntityId,
        board: GameState,
        group: String?,
    ): EffectResult {
        val (tokenId, stateWithId) = state.newEntity()
        // A battlefield-entry replacement sends it elsewhere instead — judged before a Role it
        // would displace is touched, since a Role that never enters displaces nothing.
        val entryProbe = stateWithId.withEntity(
            tokenId, ComponentContainer.of(tokenComponent, TokenComponent, ControllerComponent(tokenControllerId))
        )
        TokenEntryRedirect.divert(entryProbe, tokenId, board, zones.predicateEvaluator, cardRegistry)
            ?.let { return EffectResult.success(it.state, listOf(it.event)) }

        val events = mutableListOf<GameEvent>()
        var newState = stateWithId

        if (cardDef.typeLine.isRole) {
            for (permanentId in newState.getBattlefield().toList()) {
                val container = newState.getEntity(permanentId) ?: continue
                val attachedTo = container.get<AttachedToComponent>()?.targetId ?: continue
                if (attachedTo != hostId) continue
                val card = container.get<CardComponent>() ?: continue
                if (!card.typeLine.isRole) continue
                val roleController = newState.controllerOf(permanentId) ?: continue
                if (roleController != tokenControllerId) continue

                val transitionResult = zones.moveToZone(newState, permanentId, Zone.GRAVEYARD)
                newState = transitionResult.state
                events.addAll(transitionResult.events)
            }
        }

        var container = ComponentContainer.of(
            tokenComponent,
            TokenComponent,
            ControllerComponent(tokenControllerId),
            AttachedToComponent(hostId),
            EnteredThisTurnComponent
        )

        if (staticAbilityHandler != null) {
            container = staticAbilityHandler.addContinuousEffectComponent(container, cardDef)
            container = staticAbilityHandler.addReplacementEffectComponent(container, cardDef)
        }

        newState = newState.withEntity(tokenId, container)

        // Update the host's AttachmentsComponent
        newState = newState.updateEntity(hostId) { c ->
            val existing = c.get<AttachmentsComponent>()
            val updatedIds = (existing?.attachedIds ?: emptyList()) + tokenId
            c.with(AttachmentsComponent(updatedIds))
        }

        newState = com.wingedsheep.engine.handlers.effects.BattlefieldEntry
            .place(newState, tokenControllerId, tokenId)

        newState = EnterTappedReplacements.applyCreatedTokenEntryTap(
            newState, tokenId, tokenControllerId, beforeEntry = board, predicateEvaluator = zones.predicateEvaluator
        )
        val entered = TokenEntryReplacements.enter(
            newState, listOf(tokenId), tokenControllerId, group, beforeEntry = board,
            cardRegistry = cardRegistry, predicateEvaluator = zones.predicateEvaluator
        )
        newState = TokenEntryGroups.oweChoices(entered.state, group, entered.choosing)
        events.addAll(entered.events)

        return EffectResult.success(newState, events)
    }
}
