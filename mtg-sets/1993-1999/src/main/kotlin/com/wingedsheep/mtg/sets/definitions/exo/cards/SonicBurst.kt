package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SonicBurst = card("Sonic Burst") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard a card at random.\n" +
        "Sonic Burst deals 4 damage to any target."

    additionalCost(Costs.additional.DiscardCards(random = true))

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Brian Snõddy"
        flavorText = "Music scythes the savage beast."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05530d5a-dcb6-403e-9e35-224c7b5cf615.jpg?1783946507"
        ruling("2004-10-04", "You can’t discard more than once to target more than one creature (or player) or to do multiple amounts of damage to a single creature (or player).")
        ruling("2004-10-04", "You pick the target before you know which card is going to be discarded.")
    }
}
