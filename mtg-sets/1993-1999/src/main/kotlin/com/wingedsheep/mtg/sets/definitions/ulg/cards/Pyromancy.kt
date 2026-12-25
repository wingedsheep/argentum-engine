package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Pyromancy = card("Pyromancy") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{3}, Discard a card at random: This enchantment deals damage to any target equal to the mana " +
        "value of the discarded card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.DiscardAtRandom(1))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.discardedAsCostTotalManaValue(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Quinton Hoover"
        flavorText = "Who harnesses fire controls the world.\n—Ghitu proverb"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35a91a58-cc8b-47a3-8c53-43c32753a00d.jpg?1783946233"
        ruling("2004-10-04", "A card with X in the cost is treated as X=0.")
        ruling("2004-10-04", "You pick the target before you know which card is going to be discarded.")
    }
}
