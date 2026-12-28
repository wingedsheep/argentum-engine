package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.effects.copy.withCopyIdentity
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextBoxExchangeComponent
import com.wingedsheep.engine.state.components.identity.liveLayers
import com.wingedsheep.engine.state.components.identity.revertTextBoxExchange
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.model.EntityId

/** Full-text changes leave the underlying copiable card intact and never cause a second entry. */
internal object GraveyardText {
    fun refresh(state: GameState, registry: CardRegistry): GameState {
        var result = state
        for (id in state.getBattlefield()) {
            val current = state.getEntity(id)?.get<TextBoxExchangeComponent>()
            if (current?.anchor != null) {
                val live = current.liveLayers(state)
                if (live === current) continue
                result = result.updateEntity(id) { entity ->
                    if (live == null) entity.revertTextBoxExchange(registry)
                    else entity.with(live.copy(ownCard = current.ownCard)).withCopyIdentity(current.ownCard, registry)
                }
            }
            if (!mayChange(result, id)) continue
            val controller = result.projectedState.getController(id) ?: continue
            result = apply(result, id, controller, registry)
        }
        return result
    }

    /**
     * Give [id], on the battlefield or about to enter it under [controller], the text it has there.
     * A permanent enters with the replacement effects of the text it would have once on the
     * battlefield (CR 614.12), so a Spike on top of the graveyard brings its counters along.
     */
    fun apply(state: GameState, id: EntityId, controller: EntityId, registry: CardRegistry): GameState {
        if (!mayChange(state, id)) return state
        val entity = state.getEntity(id) ?: return state
        val change = entity.get<TextBoxExchangeComponent>()
        val own = change?.ownCard ?: entity.get<CardComponent>() ?: return state
        // Having become a copy of something else, it no longer has the ability that changed its text.
        val text = if (AbilityFlag.FULL_TEXT_OF_TOP_CREATURE !in own.baseFlags || entity.has<FaceDownComponent>()) null
        else state.getGraveyard(controller).lastOrNull()
            ?.let { state.getEntity(it)?.get<CardComponent>() }
            ?.takeIf { it.typeLine.isCreature }
        if (change?.textOf == text) return state
        return state.updateEntity(id) { current ->
            val base = current.revertTextBoxExchange(registry)
            if (text == null) base else {
                val retained = registry.getCard(own.cardDefinitionId)?.activatedAbilities.orEmpty()
                val identity = text.copy(
                    ownerId = own.ownerId,
                    imageUri = own.imageUri,
                    oracleText = text.oracleText + "\n" + own.oracleText.substringAfterLast('\n'),
                    hasActivatedAbility = true,
                    hasNonManaActivatedAbility = true,
                    copyActivatedAbilities = text.copyActivatedAbilities + retained
                )
                base.withCopyIdentity(identity, registry)
                    .with(TextBoxExchangeComponent(own, text, fromGraveyard = true))
            }
        }
    }

    /** Whether [id] has the ability, or still shows a text it gave. A one-time exchange overrides both. */
    private fun mayChange(state: GameState, id: EntityId): Boolean {
        val entity = state.getEntity(id) ?: return false
        val change = entity.get<TextBoxExchangeComponent>()
        if (change != null) return change.fromGraveyard
        return AbilityFlag.FULL_TEXT_OF_TOP_CREATURE in (entity.get<CardComponent>()?.baseFlags ?: return false)
    }
}
