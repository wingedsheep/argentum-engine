package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.CastSpellRecord
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility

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

    /** What morph and disguise charge for the cast, before anything changes it. */
    val COST = ManaCost.parse("{3}")

    /** The spell itself. Compared by identity to tell a face-down cast from a face-up one. */
    val definition = CardDefinition(
        name = "", manaCost = ManaCost.ZERO, typeLine = TYPE_LINE, creatureStats = CreatureStats(2, 2),
    )

    /** Whether [card] may be cast face down on its own account: by morph (CR 702.37c) or disguise (CR 702.168b). */
    fun hasFaceDownCast(card: CardDefinition): Boolean =
        card.keywordAbilities.any { it is KeywordAbility.Morph || it is KeywordAbility.Disguise }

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

    /** [state] as a permission to make [cast] judges it: [proposed] for a face-down cast, unchanged otherwise. */
    fun asCast(state: GameState, cast: CastSpell): GameState =
        if (cast.castFaceDown) proposed(state, cast.cardId) else state
}
