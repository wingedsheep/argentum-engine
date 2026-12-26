package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val ArcMage = card("Arc Mage") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Spellshaper"
    power = 2
    toughness = 2
    oracleText = "{2}{R}, {T}, Discard a card: This creature deals 2 damage divided as you choose among one or two " +
        "targets."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap, Costs.Discard())
        targets(AnyTarget(count = 2, minCount = 1))
        effect = Effects.DividedDamage(total = 2, minTargets = 1, maxTargets = 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62982dab-4c27-45b3-9740-38fec3df7226.jpg?1783945822"
        ruling("2004-10-04", "You can't choose zero targets. You must choose between 1 and 2 targets.")
    }
}
