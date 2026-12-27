package com.wingedsheep.engine.state.components.identity

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ActivatedAbility

/**
 * A permanent's *own* activated abilities: its definition's (at [classLevel]) plus any a copy
 * exception added to its copiable values ([CardComponent.copyActivatedAbilities], CR 707.9a), as its
 * text reads now (CR 613.1c).
 *
 * "Own" is the distinction the activation paths draw against granted abilities — both halves are
 * suppressed by face-down status and by losing all abilities, which a layer-six grant is not, and
 * only these read the permanent's text changes (CR 612.3).
 * Every reader that asks "what can this permanent itself activate?" goes through here so a copy
 * exception is never offered by the enumerator and rejected by the handler, or vice versa.
 */
fun ownActivatedAbilities(
    state: GameState,
    entityId: EntityId,
    card: CardComponent,
    cardDef: CardDefinition?,
    classLevel: Int?,
): List<ActivatedAbility> = ownActivatedAbilitiesAsPrinted(card, cardDef, classLevel).withTextChangesOf(state, entityId)

/** [ownActivatedAbilities] without text changes, for a reader that only identifies or counts them. */
fun ownActivatedAbilitiesAsPrinted(
    card: CardComponent,
    cardDef: CardDefinition?,
    classLevel: Int?,
): List<ActivatedAbility> {
    val printed = cardDef?.script?.effectiveActivatedAbilities(classLevel).orEmpty()
    return if (card.copyActivatedAbilities.isEmpty()) printed else printed + card.copyActivatedAbilities
}
