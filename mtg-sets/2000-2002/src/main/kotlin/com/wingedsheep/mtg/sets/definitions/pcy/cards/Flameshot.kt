package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Flameshot = card("Flameshot") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "You may discard a Mountain card rather than pay this spell's mana cost.\n" +
        "Flameshot deals 3 damage divided as you choose among one, two, or three target creatures."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.DiscardCards(filter = Filters.MountainCard)
        )
    )

    spell {
        val creatures = targets(TargetFilter.Creature, count = 3, minCount = 1)
        effect = Effects.DividedDamage(total = 3, minTargets = 1, maxTargets = 3, among = creatures)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f7b61a8-a1ff-4e2a-bc24-8990c61a5e5b.jpg?1783945778"
        ruling("2004-10-04", "You can’t choose zero targets. You must choose at least one target.")
    }
}
