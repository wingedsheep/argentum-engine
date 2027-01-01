package com.wingedsheep.mtg.sets

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty

/**
 * Every creature type a card prints is one [Subtype.ALL_CREATURE_TYPES] lists (CR 205.3m). A new set's
 * type missing there is no creature type to a changeling, to "choose a creature type", or to creatures
 * that would share it. Only cards that are creatures and nothing else are asked: an artifact creature
 * may be a Vehicle too.
 */
class CreatureTypeVocabularyTest : FunSpec({
    test("every creature type a card prints is in Subtype.ALL_CREATURE_TYPES") {
        MtgSetCatalog.all.flatMap { it.cards }.flatMap { listOfNotNull(it, it.backFace) }
            .filter { it.typeLine.cardTypes == setOf(CardType.CREATURE) }
            .flatMap { card -> card.typeLine.subtypes.filterNot { Subtype.isCreatureType(it.value) }.map { "${it.value}: ${card.name}" } }
            .shouldBeEmpty()
    }
})
