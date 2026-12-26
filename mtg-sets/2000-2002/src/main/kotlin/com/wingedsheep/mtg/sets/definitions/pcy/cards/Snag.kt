package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val Snag = card("Snag") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "You may discard a Forest card rather than pay this spell's mana cost.\n" +
        "Prevent all combat damage that would be dealt by unblocked creatures this turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(Costs.additional.DiscardCards(filter = Filters.ForestCard))
    )

    spell {
        effect = Effects.PreventCombatDamageFrom(GameObjectFilter.Creature.unblocked())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7401df8b-23e7-4485-9ed4-70118a66feed.jpg?1783945771"
        ruling("2008-08-01", "You may discard any card with the land type Forest, including Snow-covered Forest or non-Basic lands like Tropical Island, Murmuring Bosk, or Stomping Ground. You can even discard a card that is a land in addition to other types, such as Dryad Arbor.")
    }
}
