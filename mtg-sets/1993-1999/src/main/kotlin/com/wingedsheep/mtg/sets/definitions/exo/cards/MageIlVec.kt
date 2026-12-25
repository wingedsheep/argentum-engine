package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MageIlVec = card("Mage il-Vec") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{T}, Discard a card at random: This creature deals 1 damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.DiscardAtRandom(1))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "John Matson"
        flavorText = "Living below a flowstone foundry produces a disproportionate number of fire mages among the *il*."
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04e3e38b-2191-4b92-ae5d-bb9397d24a27.jpg?1783946512"
        ruling("2004-10-04", "You must discard a card as part of the activation cost. You can't announce the ability unless you have a card in hand.")
    }
}
