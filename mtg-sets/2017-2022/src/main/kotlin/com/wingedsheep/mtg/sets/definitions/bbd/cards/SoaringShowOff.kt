package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val SoaringShowOff = card("Soaring Show-Off") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Warrior"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, each player draws a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Sidharth Chaturvedi"
        flavorText = "Some spectators love an underdog, but others are just as happy to support a proven winner."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e6c52da-efc8-4279-b6b5-01e490bcb035.jpg?1783934864"
    }
}
