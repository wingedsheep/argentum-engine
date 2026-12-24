package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.effects.copy.withCopyIdentity
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TextBoxExchangeComponent
import com.wingedsheep.engine.state.components.identity.revertTextBoxExchange
import com.wingedsheep.sdk.core.AbilityFlag

/** Full-text changes leave the underlying copiable card intact and never cause a second entry. */
internal object GraveyardText {
    fun refresh(state: GameState, registry: CardRegistry): GameState {
        var result = state
        for (id in state.getBattlefield()) {
            val entity = state.getEntity(id) ?: continue
            val change = entity.get<TextBoxExchangeComponent>()
            val own = change?.ownCard ?: entity.get<CardComponent>() ?: continue
            if (AbilityFlag.FULL_TEXT_OF_TOP_CREATURE !in own.baseFlags || change?.fromGraveyard == false) continue
            val controller = state.projectedState.getController(id) ?: own.ownerId ?: continue
            val top = state.getGraveyard(controller).lastOrNull()
            val text = top?.let { state.getEntity(it)?.get<CardComponent>() }
                ?.takeIf { it.typeLine.isCreature && !entity.has<FaceDownComponent>() }
            if (change?.textOf == text) continue
            result = result.updateEntity(id) { current ->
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
        return result
    }
}
