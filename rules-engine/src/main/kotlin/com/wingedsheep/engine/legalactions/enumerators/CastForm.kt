package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.mechanics.AftermathCasts
import com.wingedsheep.engine.mechanics.AlternativeFaceCasts
import com.wingedsheep.engine.mechanics.CastCharacteristics
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.mechanics.withCastingCostsOf
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId

/**
 * One spell a card outside the hand can be cast as: the card itself, or one of its faces. Only the
 * chosen half of a split card is evaluated to see if it can be cast (CR 709.3a), so an offer reads
 * its name, types, targets and cost from here rather than from the card.
 */
internal class CastForm(
    private val context: EnumerationContext,
    val cardId: EntityId,
    /** The [CastSpell.faceIndex] that casts this form; null casts the card itself. */
    val faceIndex: Int?,
    /** The whole card, or null for a card the registry doesn't know. */
    val printed: CardDefinition?,
    /** The spell's characteristics, or null for a card the registry doesn't know. */
    val spell: CardDefinition?,
    /** The card as this spell: a face's own name, cost, types and colours. */
    val card: CardComponent,
) {
    /** [spell] when it is a face, for checks that otherwise read the card's own characteristics. */
    val castAs: CardDefinition? get() = spell.takeIf { faceIndex != null }

    /**
     * The state with this form announced, for a permission to cast *spells* matching a filter: that
     * filter judges the half, as `CastValidator` does. Costs a projection, so ask only once such a
     * permission exists.
     */
    val announced: GameState by lazy {
        if (faceIndex == null) context.state
        else CastCharacteristics.announce(context.state, CastSpell(context.playerId, cardId, faceIndex = faceIndex), context.cardRegistry)
    }

    /** The colours mana restrictions judge this spell by. */
    val colors: Set<Color> get() = castAs?.let { context.state.projectedState.spellColors(context.playerId, it.colors, cardId) }
        ?: context.state.projectedState.colorSetOf(cardId)

    /** What conditional mana is judged against when it pays for this spell. */
    val payment: SpellPaymentContext? by lazy { context.paymentFor(cardId, card, colors) }
}

/**
 * The forms [cardId] can be cast as from where it is. A split card is only ever one of its halves
 * (CR 709.3), and an aftermath half only from a graveyard (CR 702.127a). Every other card is itself,
 * or its Adventure, its Omen or a modal double-faced card's spell side: what lets it be cast judges the
 * spell it would be (CR 601.3e), so a grant to instant and sorcery cards reaches a creature card's Adventure.
 */
internal fun castForms(context: EnumerationContext, cardId: EntityId, fromGraveyard: Boolean): List<CastForm> {
    val card = context.state.getEntity(cardId)?.get<CardComponent>() ?: return emptyList()
    val definition = context.cardRegistry.getCard(card.cardDefinitionId)?.withCastingCostsOf(context.state, cardId)
    val faces: List<Int?> = when {
        definition == null -> listOf(null)
        else -> AlternativeFaceCasts.castFaceIndices(definition)
            .filter { fromGraveyard || !AftermathCasts.isAftermathFace(definition, it) }
    }
    return faces.map { index ->
        val face = index?.let { context.costCalculator.faceCharacteristics(definition!!, definition.cardFaces[it]) }
        CastForm(context, cardId, index, definition, face ?: definition, face?.let(card::asFace) ?: card)
    }
}

/** The castable forms of every card of [cardIds], in order. */
internal fun castForms(context: EnumerationContext, cardIds: List<EntityId>, fromGraveyard: Boolean): List<CastForm> =
    cardIds.flatMap { castForms(context, it, fromGraveyard) }

/** This card with only [face]'s characteristics, as the spell has on the stack. */
internal fun CardComponent.asFace(face: CardDefinition): CardComponent = copy(
    name = face.name, manaCost = face.manaCost, typeLine = face.typeLine, colors = face.colors,
    baseKeywords = face.keywords, manaValueOverride = null,
)
