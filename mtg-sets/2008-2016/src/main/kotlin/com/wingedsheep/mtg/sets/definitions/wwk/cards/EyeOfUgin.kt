package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

/**
 * Eye of Ugin
 * Legendary Land
 * Colorless Eldrazi spells you cast cost {2} less to cast.
 * {7}, {T}: Search your library for a colorless creature card, reveal it, put it into your hand,
 * then shuffle.
 *
 * A Changeling spell is an Eldrazi in every zone (CR 702.73a), so a colorless one (Universal
 * Automaton) is reduced too. The reduction only touches the generic part of the cost.
 */
val EyeOfUgin = card("Eye of Ugin") {
    manaCost = ""
    colorIdentity = ""
    typeLine = "Legendary Land"
    oracleText = "Colorless Eldrazi spells you cast cost {2} less to cast.\n" +
        "{7}, {T}: Search your library for a colorless creature card, reveal it, put it into your hand, then shuffle."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless).withSubtype(Subtype.ELDRAZI)),
            modification = CostModification.ReduceGeneric(2),
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{7}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Creature.withCardPredicate(CardPredicate.IsColorless),
            count = 1,
            destination = SearchDestination.HAND,
            reveal = true,
            shuffleAfter = true,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "136"
        artist = "James Paick"
        flavorText = "An eye closes. A race awakens."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3b21941-1b7d-4fde-8b1d-7edbd5e5b796.jpg?1783942038"
        ruling(
            "2013-04-15",
            "Mistform Ultimus and creatures with changeling are Eldrazi. If they become colorless, possibly due to Mycosynth Lattice, Eye of Ugin would reduce the cost to cast them by {2}."
        )
        ruling("2010-03-01", "Eye of Ugin doesn't have a mana ability.")
        ruling(
            "2010-03-01",
            "Eye of Ugin's second ability lets you find any colorless creature card in your deck, such as an artifact creature card that has no colored mana symbols in its mana cost, or a creature card that's become colorless due to Mycosynth Lattice."
        )
    }
}
