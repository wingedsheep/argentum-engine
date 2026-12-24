package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TwoHeadedHellkite = card("Two-Headed Hellkite") {
    manaCost = "{1}{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, menace, haste\n" +
        "Whenever this creature attacks, draw two cards."

    keywords(Keyword.FLYING, Keyword.MENACE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Fajareka Setiawan"
        flavorText = "Eons ago, the ur-dragon roared. Its descendants still carry the echo across the Multiverse."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d5cf3a1-2228-4143-b07d-de082380b5e7.jpg?1783921474"
    }
}
