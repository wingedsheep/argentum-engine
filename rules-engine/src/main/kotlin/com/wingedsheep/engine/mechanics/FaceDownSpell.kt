package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.CastSpellRecord
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.EntityId

/**
 * A card cast face down, as the rules see it. CR 708.4: effects and prohibitions that would apply to
 * casting an object with the face-down characteristics — and not the face-up card's — are applied to
 * casting it. Morph and disguise both name a 2/2 creature with no text, name, subtypes or mana cost
 * (CR 702.37a, 702.168a).
 *
 * The entity keeps its real [CardComponent] while it is cast and on the stack, so a filter about "the
 * spell you cast" has to be matched against [proposed] instead of the state as it is.
 */
internal object FaceDownSpell {

    private val TYPE_LINE = TypeLine.parse("Creature")
    val definition = com.wingedsheep.sdk.model.CardDefinition(
        name = "", manaCost = ManaCost.ZERO, typeLine = TYPE_LINE, creatureStats = CreatureStats(2, 2),
    )

    fun characteristics(card: CardComponent): CardComponent = card.copy(
        name = "", manaCost = ManaCost.ZERO, typeLine = TYPE_LINE, oracleText = "",
        colors = emptySet(), baseStats = CreatureStats(2, 2), baseKeywords = emptySet(),
        baseFlags = emptySet(), spellEffect = null, manaValueOverride = null,
        hasNonManaActivatedAbility = false, hasActivatedAbility = false, hasCycling = false, hasKicker = false,
    )

    /** The same for the cast-history [record] of a spell that was cast face down. */
    fun characteristics(record: CastSpellRecord): CastSpellRecord =
        record.copy(typeLine = TYPE_LINE, manaValue = 0, colors = emptySet(), name = null)

    /** [state] with [cardId] carrying its face-down characteristics — for matching only, never kept. */
    fun proposed(state: GameState, cardId: EntityId): GameState {
        val card = state.getEntity(cardId)?.get<CardComponent>() ?: return state
        return state.updateEntity(cardId) { it.with(characteristics(card)) }
    }
}
