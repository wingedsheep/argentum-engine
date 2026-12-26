package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val PlaneswalkersFury = card("Planeswalker's Fury") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{3}{R}: Target opponent reveals a card at random from their hand. This enchantment deals damage " +
        "equal to that card's mana value to that player. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Mana("{3}{R}")
        timing = TimingRule.SorcerySpeed
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, opponent.asPlayer)
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            ifNotEmpty(revealed) {
                run(Effects.DealDamage(DynamicAmounts.manaValueSumOf(revealed), opponent))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fa09e3a-bc7e-4292-aa5d-ce97c1b1f79f.jpg?1783945615"
        ruling("2004-10-04", "If the opponent has no cards in hand, then no damage is dealt.")
    }
}
