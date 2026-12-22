package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MerfolkSeer = card("Merfolk Seer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature dies, you may pay {1}{U}. If you do, draw a card."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.MayPay(ManaCost.parse("{1}{U}"), then = Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Steve Luke"
        flavorText = "The sea leaves no room for tears.\n—Zhalfirin adage"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63139890-e860-4791-9bb6-b79bb361ef8b.jpg?1783947106"
    }
}
