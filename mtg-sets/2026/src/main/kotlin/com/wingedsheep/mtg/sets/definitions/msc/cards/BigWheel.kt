package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val BigWheel = card("Big Wheel") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Vehicle"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "When this Vehicle enters, you may discard a card. If you do, draw a card.\n" +
        "Crew 2 (Tap any number of creatures you control with total power 2 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Effects.DrawCards(1)))
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "679"
        artist = "Maxim Ruabtsev"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e21f21d0-d2a4-4617-bda1-72b683fe3011.jpg?1783903054"
    }
}
