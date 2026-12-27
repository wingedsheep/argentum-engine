package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PlaneswalkersMirth = card("Planeswalker's Mirth") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{3}{W}: Target opponent reveals a card at random from their hand. You gain life equal to that " +
        "card's mana value."

    activatedAbility {
        cost = Costs.Mana("{3}{W}")
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, opponent.asPlayer)
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            ifNotEmpty(revealed) {
                run(Effects.GainLife(DynamicAmounts.manaValueSumOf(revealed)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "John Matson"
        flavorText = "\"I enjoy a good joke as much as the next guy.\"\n—Commodore Guff"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0205d094-c846-4aa0-ade8-2a52c57b11da.jpg?1783945629"
        ruling("2004-10-04", "If the opponent has no cards in hand, then no life is gained.")
    }
}
