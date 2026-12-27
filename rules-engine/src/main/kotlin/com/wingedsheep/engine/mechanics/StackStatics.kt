package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility

/** Unlike a command zone or graveyard, the stack is shared. Visit each face-up spell once, as its text now reads. */
internal inline fun <reified T : StaticAbility> GameState.forEachStackStatic(
    cards: CardRegistry,
    visit: (source: EntityId, controller: EntityId, ability: T) -> Unit
) {
    for (id in stack) {
        val entity = getEntity(id) ?: continue
        val spell = entity.get<SpellOnStackComponent>() ?: continue
        if (spell.castFaceDown) continue
        val card = entity.get<CardComponent>() ?: continue
        val statics = cards.getCard(card.cardDefinitionId)?.script?.staticAbilities ?: continue
        for (scoped in statics) {
            if (scoped !is ZoneScopedStaticAbility || Zone.STACK !in scoped.activeZones) continue
            val ability = scoped.ability as? T ?: continue
            visit(id, spell.casterId, TextChanges.of(this, id)?.let { ability.applyTextReplacement(it) as T } ?: ability)
        }
    }
}
